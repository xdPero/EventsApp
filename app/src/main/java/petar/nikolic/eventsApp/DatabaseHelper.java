package petar.nikolic.eventsApp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {


    private static final String IME_BAZE = "EventsApp.db";
    private static final int VERZIJA = 1;
    public static final String TABLE_USERS = "users";   // naziv prve tabele
    public static final String TABLE_EVENTS = "events"; //naziv druge tabele
    public static final String COL_USERS_USER_ID = "id";
    public static final String COL_USERS_USERNAME = "username";
    public static final String COL_USERS_EMAIL = "email";
    public static final String COL_USERS_PASSWORD = "password";
    /*public static final String COL_EVENTS_USER_ID = "id";
    public static final String COL_EVENTS_NAZIV = "naziv";
    public static final String COL_EVENTS_OPIS = "opis";
    public static final String COL_EVENTS_LOKACIJA = "lokacija";
    public static final String COL_EVENTS_DATUMVREME = "datumVreme";
    public static final String COL_EVENTS_KATEGORIJA = "kategorija";
    public static final String COL_EVENTS_PROMOTED = "promoted";
    public static final String COL_EVENTS_KAPACITET = "kapacitet";
    public static final String COL_EVENTS_BRPRISUTNIH = "brojPrisutnih";
    public static final String COL_EVENTS_PROSECNA = "prosecnaOcena";
    public static final String COL_EVENTS_BROCENA = "brojOcena";*/

    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + " ("
            + COL_USERS_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COL_USERS_USERNAME + " TEXT UNIQUE NOT NULL, "
            + COL_USERS_EMAIL + " TEXT UNIQUE NOT NULL,"
            + COL_USERS_PASSWORD + " TEXT NOT NULL);";

    private static final String CREATE_TABLE_EVENTS =
            "CREATE TABLE events (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "naziv TEXT NOT NULL, " +
                    "opis TEXT, " +
                    "lokacija TEXT NOT NULL, " +
                    "datumVreme TEXT NOT NULL, " +
                    "kategorija TEXT NOT NULL, " +
                    "promoted INTEGER DEFAULT 0 CHECK(promoted IN (0,1)), " +
                    "kapacitet INTEGER DEFAULT 0 CHECK(kapacitet >= 0), " +
                    "brojPrisutnih INTEGER DEFAULT 0 CHECK(brojPrisutnih >= 0), " +
                    "prosecnaOcena REAL DEFAULT 0 CHECK(prosecnaOcena BETWEEN 0 AND 5), " +
                    "brojOcena INTEGER DEFAULT 0 CHECK(brojOcena >= 0), " +
                    "CHECK(promoted = 0 OR kapacitet > 0), " +
                    "CHECK(promoted = 0 OR brojPrisutnih <= kapacitet)" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, IME_BAZE, null, VERZIJA);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(CREATE_TABLE_USERS);
        sqLiteDatabase.execSQL(CREATE_TABLE_EVENTS);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(sqLiteDatabase);
    }
}
