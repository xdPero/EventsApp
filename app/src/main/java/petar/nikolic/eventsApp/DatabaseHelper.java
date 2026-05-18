package petar.nikolic.eventsApp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventsApp.db";
    private static final int DATABASE_VERSION = 1;

    // users tabela
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_USERNAME = "username";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "lozinka";

    // events tabela
    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_ID = "id";
    public static final String COL_EVENT_NAME = "naziv";
    public static final String COL_EVENT_DESCRIPTION = "opis";
    public static final String COL_EVENT_LOCATION = "lokacija";
    public static final String COL_EVENT_DATETIME = "datumVreme";
    public static final String COL_EVENT_CATEGORY = "kategorija";
    public static final String COL_EVENT_PROMOTED = "promoted";
    public static final String COL_EVENT_CAPACITY = "kapacitet";
    public static final String COL_EVENT_ATTENDEES = "brojPrisutnih";
    public static final String COL_EVENT_AVG_RATING = "prosecnaOcena";
    public static final String COL_EVENT_RATINGS_COUNT = "brojOcena";

    // attendance tabela
    public static final String TABLE_ATTENDANCE = "attendance";
    public static final String COL_ATT_ID = "id";
    public static final String COL_ATT_USER_ID = "userId";
    public static final String COL_ATT_EVENT_ID = "eventId";
    public static final String COL_ATT_PRESENCE = "prisustvo";

    // ratings tabela
    public static final String TABLE_RATINGS = "ratings";
    public static final String COL_RATING_ID = "id";
    public static final String COL_RATING_USER_ID = "userId";
    public static final String COL_RATING_EVENT_ID = "eventId";
    public static final String COL_RATING_VALUE = "rating";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        //users tabela
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COL_USER_PASSWORD + " TEXT NOT NULL"
                + ");";
        sqLiteDatabase.execSQL(CREATE_USERS_TABLE);

    //events tabela
        String CREATE_EVENTS_TABLE = "CREATE TABLE " + TABLE_EVENTS + " ("
                + COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_EVENT_NAME + " TEXT NOT NULL, "
                + COL_EVENT_DESCRIPTION + " TEXT, "
                + COL_EVENT_LOCATION + " TEXT NOT NULL, "
                + COL_EVENT_DATETIME + " TEXT NOT NULL, "
                + COL_EVENT_CATEGORY + " TEXT NOT NULL, "
                + COL_EVENT_PROMOTED + " INTEGER DEFAULT 0, "
                + COL_EVENT_CAPACITY + " INTEGER DEFAULT 0, "
                + COL_EVENT_ATTENDEES + " INTEGER DEFAULT 0, "
                + COL_EVENT_AVG_RATING + " REAL DEFAULT 0, "
                + COL_EVENT_RATINGS_COUNT + " INTEGER DEFAULT 0, "
                + "CHECK (" + COL_EVENT_PROMOTED + " IN (0, 1)), "
                + "CHECK (" + COL_EVENT_CAPACITY + " >= 0), "
                + "CHECK (" + COL_EVENT_ATTENDEES + " >= 0), "
                + "CHECK (" + COL_EVENT_AVG_RATING + " BETWEEN 0 AND 5), "
                + "CHECK (" + COL_EVENT_RATINGS_COUNT + " >= 0), "
                + "CHECK (" + COL_EVENT_PROMOTED + " = 0 OR " + COL_EVENT_CAPACITY + " > 0), "
                + "CHECK (" + COL_EVENT_PROMOTED + " = 0 OR " + COL_EVENT_ATTENDEES + " <= " + COL_EVENT_CAPACITY + ")"
                + ");";
        sqLiteDatabase.execSQL(CREATE_EVENTS_TABLE);

        //attendance tabela
        String CREATE_ATTENDANCE_TABLE = "CREATE TABLE " + TABLE_ATTENDANCE + " ("
                + COL_ATT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ATT_USER_ID + " INTEGER NOT NULL, "
                + COL_ATT_EVENT_ID + " INTEGER NOT NULL, "
                + COL_ATT_PRESENCE + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COL_ATT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "), "
                + "FOREIGN KEY(" + COL_ATT_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + COL_EVENT_ID + "), "
                + "CHECK (" + COL_ATT_PRESENCE + " IN ('ZAINTERESOVAN', 'PRISUSTVUJE')), "
                + "UNIQUE(" + COL_ATT_USER_ID + ", " + COL_ATT_EVENT_ID + ")"
                + ");";
        sqLiteDatabase.execSQL(CREATE_ATTENDANCE_TABLE);

        //ratings tabela
        String CREATE_RATINGS_TABLE = "CREATE TABLE " + TABLE_RATINGS + " ("
                + COL_RATING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_RATING_USER_ID + " INTEGER NOT NULL, "
                + COL_RATING_EVENT_ID + " INTEGER NOT NULL, "
                + COL_RATING_VALUE + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + COL_RATING_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "), "
                + "FOREIGN KEY(" + COL_RATING_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + COL_EVENT_ID + "), "
                + "CHECK (" + COL_RATING_VALUE + " BETWEEN 1 AND 5), "
                + "UNIQUE(" + COL_RATING_USER_ID + ", " + COL_RATING_EVENT_ID + ")"
                + ");";
        sqLiteDatabase.execSQL(CREATE_RATINGS_TABLE);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_RATINGS);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        sqLiteDatabase.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(sqLiteDatabase);
    }

    public Cursor loginUser(String username, String password)
    {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USER_ID + ", " + COL_USER_PASSWORD + " FROM " + TABLE_USERS
                + " WHERE " + COL_USER_USERNAME + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{username});

        if (cursor != null && cursor.moveToFirst())
        {
            int passIndex = cursor.getColumnIndexOrThrow(COL_USER_PASSWORD);
            String hashedPassword = cursor.getString(passIndex);

            if (PasswordHasher.verifyPassword(password, hashedPassword))
            {
                return cursor;
            }
        }
        if (cursor!=null) cursor.close();
        return null;
    }
    public boolean updatePassword(int userId, String newPassword)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        String newHashedPassword = PasswordHasher.hashPassword(newPassword);
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASSWORD, newHashedPassword);
        int rows = db.update(TABLE_USERS, cv, COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        return rows>0;
    }
    public boolean registerUser(String username, String email, String password)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        String hashedPass = PasswordHasher.hashPassword(password);
        ContentValues cv = new ContentValues();

        cv.put(COL_USER_USERNAME, username);
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASSWORD, hashedPass);
        long rezultat = db.insert(TABLE_USERS, null,cv);
        return rezultat != -1;

    }

    public int getUserIdByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS + " WHERE " + COL_USER_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username});

        int id = -1;
        if (cursor != null && cursor.moveToFirst()) {
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID));
            cursor.close();
        }
        return id;
    }

    public String getEmailByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COL_USER_EMAIL + " FROM " + TABLE_USERS + " WHERE " + COL_USER_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username});

        String email = null;
        if (cursor != null && cursor.moveToFirst()) {
            int emailIndex = cursor.getColumnIndexOrThrow(COL_USER_EMAIL);
            email = cursor.getString(emailIndex);
            cursor.close();
        }
        return email;
    }


}
