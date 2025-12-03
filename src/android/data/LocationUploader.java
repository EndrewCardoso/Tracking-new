package tracking.data;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import tracking.util.Preferences;

public class LocationUploader {

    private final DatabaseHelper helper;
    private final Context appCtx;

    public LocationUploader(Context ctx, DatabaseHelper helper) {
        this.helper = helper;
        this.appCtx = ctx.getApplicationContext();
    }

    public void uploadAll() {
        SQLiteDatabase db = helper.getWritableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, latitude, longitude, accuracy, speed, bearing, provider, locDateTime " +
                "FROM " + DatabaseHelper.T_LOC + " ORDER BY id ASC", null);

        JSONArray json = new JSONArray();
        List<Long> ids = new ArrayList<>();

        String userId = Preferences.getUserId(appCtx);

        try {
            while (c.moveToNext()) {
                JSONObject obj = new JSONObject()
                        .put("id", c.getLong(0))
                        .put("latitude", c.getDouble(1))
                        .put("longitude", c.getDouble(2))
                        .put("accuracy", c.getDouble(3))
                        .put("speed", c.getDouble(4))
                        .put("bearing", c.getDouble(5))
                        .put("provider", c.getString(6))
                        .put("locDateTime", c.getString(7))
                        .put("userId", userId);
                
                json.put(obj);
                ids.add(c.getLong(0));
            }
        } catch (Exception e) {
            Log.e("Track", "Erro lendo DB: " + e);
            return;
        } finally {
            c.close();
        }

        if (json.length() == 0) {
            Log.d("Track", "Nenhum registro para enviar");
            return;
        }

        boolean success = sendJson(json);

        if (success) {
            try {
                db.beginTransaction();
                for (Long id : ids) {
                    db.delete(DatabaseHelper.T_LOC, "id=?", new String[]{ String.valueOf(id) });
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        }
    }

    private boolean sendJson(JSONArray data) {
        HttpURLConnection conn = null;
        try {
            String urlApi = Preferences.getUrlApi(appCtx);
            String token = Preferences.getTokenApi(appCtx);

            URL url = new URL(urlApi);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Accept", "application/json");
            if (token != null && !token.isEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer " + token);
            }

            try (OutputStream os = conn.getOutputStream()) {
                os.write(data.toString().getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            boolean state = conn.getResponseCode() == 200;
            if (state) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));

                String inputLine;
                StringBuilder content = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    content.append(inputLine);
                }
                in.close();
            }

            return state;

        } catch (Exception e) {
            Log.e("Track", "Falha ao enviar: " + e);
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }
}