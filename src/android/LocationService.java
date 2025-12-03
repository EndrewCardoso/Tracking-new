package tracking;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;

import androidx.core.app.NotificationCompat;       // <- ANDROIDX CORRETO
import androidx.core.app.NotificationManagerCompat; // <- CHECAR PERMISSÃO DE NOTIFICAÇÃO

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

import java.util.prefs.Preferences;

import org.json.JSONObject;

import tracking.data.DatabaseHelper;
import tracking.data.LocationUploader;
import tracking.data.LocationEntity;
import tracking.data.LocationRepository;

import java.time.Instant;

public class LocationService extends Service {
    private static final String CHANNEL_ID = "tracking_channel";
    private static final int NOTIF_ID = 11001;

    private FusedLocationProviderClient fused;
    private LocationCallback callback;
    private long intervalMs = 60000L;

     private LocationRepository repo;

    @Override
    public void onCreate() {
        super.onCreate();
        fused = LocationServices.getFusedLocationProviderClient(this);
        repo  = new LocationRepository(getApplicationContext());
        createNotificationChannel();
        Log.d("Track", "Serviço criado");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Tracking.isRunning = true;
        intervalMs = (intent != null) ? intent.getLongExtra("intervalMs", 60000L) : 60000L;

        Log.d("Track", "Serviço ON, intervalMs: " + intervalMs);

        startInForeground();
        startLocationUpdates();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        Tracking.isRunning = false;
        stopLocationUpdates();
        Log.d("Track", "Serviço OFF");
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Intent restart = new Intent(getApplicationContext(), LocationService.class);
        restart.setPackage(getPackageName());

        PendingIntent pi = PendingIntent.getService(
                this,
                1,
                restart,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        android.app.AlarmManager am = (android.app.AlarmManager) getSystemService(Context.ALARM_SERVICE);

        long triggerAt = android.os.SystemClock.elapsedRealtime() + 1000;

        if (android.os.Build.VERSION.SDK_INT >= 31) {
            am.setAndAllowWhileIdle(android.app.AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi);
        } else {
            am.setExactAndAllowWhileIdle(android.app.AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi);
        }

        super.onTaskRemoved(rootIntent);
    }

    private void startInForeground() {
        Intent openApp = getPackageManager().getLaunchIntentForPackage(getPackageName());
        PendingIntent pi = null;
        if (openApp != null) {
            int flags = Build.VERSION.SDK_INT >= 23
                    ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    : PendingIntent.FLAG_UPDATE_CURRENT;
            pi = PendingIntent.getActivity(this, 0, openApp, flags);
        }

        Notification notif = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Rastreando localização")
                .setContentText("O rastreamento está ativo.")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setOngoing(true)
                .setContentIntent(pi)
                .build();

        try {
            startForeground(NOTIF_ID, notif);
        } catch (Exception ex) {
            Log.e("Track", "startForeground falhou: " + ex);
            stopSelf();
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager mgr = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "Rastreamento",
                    NotificationManager.IMPORTANCE_LOW
            );
            mgr.createNotificationChannel(ch);
        }
    }

    private void startLocationUpdates() {
        LocationRequest req = LocationRequest.create();
        req.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        req.setInterval(intervalMs);
        req.setFastestInterval(intervalMs);

        callback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                if (result == null || result.getLocations() == null) return;
                for (android.location.Location l : result.getLocations()) {
                    try {
                        LocationEntity loc = new LocationEntity();
                        loc.latitude    = l.getLatitude();
                        loc.longitude   = l.getLongitude();
                        loc.accuracy    = l.hasAccuracy() ? l.getAccuracy() : 0f;
                        loc.speed       = l.hasSpeed() ? l.getSpeed() : 0f;
                        loc.bearing     = l.hasBearing() ? l.getBearing() : 0f;
                        loc.provider    = (l.getProvider() == null) ? "fused" : l.getProvider();
                        loc.locDateTime = Instant.now().toString();

                        repo.insertAsync(loc);

                        new Thread(() -> {
                            try {
                                DatabaseHelper dbHelper = new DatabaseHelper(getApplicationContext());
                                LocationUploader uploader = new LocationUploader(getApplicationContext(), dbHelper);
                                uploader.uploadAll();
                            } catch (Exception ex) {
                                Log.e("Track", "Erro upload: " + ex);
                            }
                        }).start();
                    } catch (Exception ignored) {}
                }
            }
        };

        fused.requestLocationUpdates(req, callback, getMainLooper());
    }

    private void stopLocationUpdates() {
        if (callback != null) {
            fused.removeLocationUpdates(callback);
            callback = null;
        }
    }
}