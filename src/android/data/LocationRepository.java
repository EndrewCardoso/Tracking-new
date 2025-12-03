package tracking.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LocationRepository {

    private final DatabaseHelper helper;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    public LocationRepository(Context ctx) {
        this.helper = new DatabaseHelper(ctx.getApplicationContext());
    }

    public void insertAsync(LocationEntity loc) {
        io.execute(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("latitude",   loc.latitude);
            cv.put("longitude",  loc.longitude);
            cv.put("accuracy",   loc.accuracy);
            cv.put("speed",      loc.speed);
            cv.put("bearing",    loc.bearing);
            cv.put("provider",   loc.provider);
            cv.put("locDateTime",loc.locDateTime);
            cv.put("sent",       loc.sent ? 1 : 0);
            cv.put("retries",    loc.retries);
            db.insert(DatabaseHelper.T_LOC, null, cv);
        });
    }
}