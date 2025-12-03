package tracking.util;

import android.content.Context;
import android.content.SharedPreferences;

public class Preferences {
    private static final String P = "tracking_prefs";
    private static final String TOKEN_API = "token";
    private static final String URL_API   = "url";
    private static final String USER_ID   = "userId";
    private static final String K_ENABLED = "enabled";
    
    public static void setTokenApi(Context ctx, String tokenApi){
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putString(TOKEN_API, tokenApi).apply();
    }
    public static String getTokenApi(Context ctx){
        return ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getString(TOKEN_API, "");
    }
    
    public static void setUrlApi(Context ctx, String urlApi){
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putString(URL_API, urlApi).apply();
    }
    public static String getUrlApi(Context ctx){
        return ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getString(URL_API, "");
    }
    
    public static void setUserId(Context ctx, String userId){
        ctx.getSharedPreferences(P, Context.MODE_PRIVATE).edit().putString(USER_ID, userId).apply();
    }
    public static String getUserId(Context ctx){
        return ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getString(USER_ID, "");
    }

    public static void setTrackingEnabled(Context ctx, boolean v){
        SharedPreferences sp = ctx.getSharedPreferences(P, Context.MODE_PRIVATE);
        sp.edit().putBoolean(K_ENABLED, v).apply();
    }
    public static boolean isTrackingEnabled(Context ctx){
        return ctx.getSharedPreferences(P, Context.MODE_PRIVATE).getBoolean(K_ENABLED, false);
    }
}