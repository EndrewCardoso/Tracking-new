package tracking;

import java.lang.reflect.Parameter;

import org.apache.cordova.*;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.content.Context;
import android.content.Intent;

import tracking.util.Preferences;

public class Tracking extends CordovaPlugin {
    static volatile boolean isRunning = false;

    @Override
    public boolean execute(String action, JSONArray args, final CallbackContext cb) throws JSONException {
        Context appCtx = this.cordova.getActivity().getApplicationContext();

        if ("start".equals(action)) {
            long intervalMs = 60000L;
            String userId = "";
            String urlApi = "";
            String tokenApi = "";

            if (args.optJSONObject(0) != null) {
                JSONObject opt = args.optJSONObject(0);

                intervalMs = opt.optLong("intervalMs", 60000L);
                userId = opt.optString("userId", "");
                urlApi = opt.optString("urlApi", "");
                tokenApi = opt.optString("tokenApi", "");
            }

            Preferences.setTokenApi(appCtx, tokenApi);
            Preferences.setUrlApi(appCtx, urlApi);
            Preferences.setUserId(appCtx, userId);
            Preferences.setTrackingEnabled(appCtx, true);

            Intent i = new Intent(appCtx, LocationService.class);
            i.putExtra("intervalMs", intervalMs);
            appCtx.startForegroundService(i);

            cb.success();
            return true;
        }

        if ("stop".equals(action)) {
            Preferences.setTrackingEnabled(appCtx, false);
            Intent i = new Intent(appCtx, LocationService.class);
            appCtx.stopService(i);

            cb.success();
            return true;
        }

        if ("status".equals(action)) {
            try {
                boolean running = Preferences.isTrackingEnabled(appCtx);
                String userId = Preferences.getUserId(appCtx);
                
                cb.success("{\"running\":" + running + ",\"userId\":\"" + userId + "\"}");
            } catch (Exception e) {
                cb.error(e.getMessage());
            }
            return true;
        }

        return false;
    }
}