package tracking.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "tracking.db";
    private static final int DB_VERSION = 1;

    public static final String T_LOC = "locations";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL(
          "CREATE TABLE IF NOT EXISTS " + T_LOC + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "latitude REAL NOT NULL," +
            "longitude REAL NOT NULL," +
            "accuracy REAL," +
            "speed REAL," +
            "bearing REAL," +
            "provider TEXT," +
            "locDateTime TEXT NOT NULL," +
            "sent INTEGER DEFAULT 0," +
            "retries INTEGER DEFAULT 0" +
          ");"
        );
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_locations_sent_time ON " + T_LOC + " (sent);");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
}