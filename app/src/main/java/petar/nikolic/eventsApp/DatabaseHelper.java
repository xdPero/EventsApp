package petar.nikolic.eventsApp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventsApp.db";
    private static final int DATABASE_VERSION = 7;

    // users tabela
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_USERNAME = "username";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "lozinka";
    public static final String COL_SERVER_ID = "serverId";
    public static final String COL_IS_ADMIN = "isAdmin";

    // events tabela
    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_ID = "id";
    public static final String COL_EVENT_SERVER_ID = "server_id";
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
        // users tabela
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SERVER_ID + " TEXT UNIQUE, "
                + COL_USER_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COL_USER_PASSWORD + " TEXT NOT NULL, "
                + COL_IS_ADMIN + " INTEGER DEFAULT 0 CHECK(" + COL_IS_ADMIN + " IN (0,1))"
                + ");";
        sqLiteDatabase.execSQL(CREATE_USERS_TABLE);

        // events tabela
        String CREATE_EVENTS_TABLE = "CREATE TABLE " + TABLE_EVENTS + " ("
                + COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_EVENT_SERVER_ID + " TEXT UNIQUE, "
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
                + "expired INTEGER DEFAULT 0"
                + ");";
        sqLiteDatabase.execSQL(CREATE_EVENTS_TABLE);

        // attendance tabela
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

        // ratings tabela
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

        insertInitialEvents(sqLiteDatabase);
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

    public Cursor loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USER_ID + ", " + COL_USER_PASSWORD + " FROM " + TABLE_USERS
                + " WHERE " + COL_USER_USERNAME + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{username});

        if (cursor != null && cursor.moveToFirst()) {
            int passIndex = cursor.getColumnIndexOrThrow(COL_USER_PASSWORD);
            String hashedPassword = cursor.getString(passIndex);

            if (PasswordHasher.verifyPassword(password, hashedPassword)) {
                return cursor;
            }
        }
        if (cursor != null) cursor.close();
        return null;
    }

    public boolean updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        String newHashedPassword = PasswordHasher.hashPassword(newPassword);
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASSWORD, newHashedPassword);
        int rows = db.update(TABLE_USERS, cv, COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean registerUser(String serverId, String username, String email, String password, boolean isAdmin) {
        SQLiteDatabase db = this.getWritableDatabase();
        String hashedPass = PasswordHasher.hashPassword(password);
        ContentValues cv = new ContentValues();

        cv.put(COL_SERVER_ID, serverId);
        cv.put(COL_USER_USERNAME, username);
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASSWORD, hashedPass);
        cv.put(COL_IS_ADMIN, isAdmin?1:0);
        long rezultat = db.insert(TABLE_USERS, null, cv);
        return rezultat != -1;
    }

    public int getUserIdByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS + " WHERE " + COL_USER_USERNAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username});

        int id = -1;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID));
            }
            cursor.close();
        }
        return id;
    }

    public Event getEventById(int eventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(eventId)});

        Event event = null;
        if (cursor != null && cursor.moveToFirst()) {
            event = createEventFromCursor(cursor);
            cursor.close();
        }
        return event;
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

    private void insertInitialEvents(SQLiteDatabase db) {
        String[][] initialEvents = {
                {"Fontana Bajić", "Tradicionalna studentska žurka", "Studentski dom Bajić", "29.05.2026 21:00", "Party", "0", "0"},
                {"Brucošijada na Sajmu", "Doček nove generacije studenata", "Novosadski Sajam", "15.03.2026 22:00", "Party", "1", "1500"},
                {"Klub 20/44", "Letnja žurka na splavu", "Savski kej, Beograd", "22.06.2026 23:30", "Party", "0", "0"},

                {"EXIT Festival", "Nezaboravan provod na tvrđavi", "Petrovaradinska tvrđava", "10.07.2026 19:00", "Festival", "1", "20000"},
                {"Belgrade Beer Fest", "Festival piva i rok muzike", "Ušće, Beograd", "15.04.2026 18:00", "Festival", "0", "10000"},
                {"Lovefest", "Muzički vikend u Vrnjačkoj Banji", "Vrnjačka Banja", "06.08.2026 20:00", "Festival", "0", "0"},

                {"Godišnje Fore", "Veče stand-up komedije", "Pozorište mladih", "05.11.2026 20:00", "Stand-Up & Theater", "0", "200"},
                {"Gospođa Ministarka", "Predstava po delu Branislava Nušića", "Srpsko narodno pozorište", "18.06.2026 19:30", "Stand-Up & Theater", "1", "500"},
                {"Pub Kviz: Opšte Znanje", "Skupi ekipu i pokaži znanje", "Beer Garden", "12.06.2026 20:00", "Stand-Up & Theater", "0", "0"},

                {"Koncert Partibrejkersa", "Čist rock and roll spektakl", "Dom Omladine", "05.06.2026 21:00", "Concert", "1", "1200"},
                {"Akustično Veče", "Svirka uživo u laganom ritmu", "Gradska Pivnica", "15.05.2026 20:30", "Concert", "0", "0"},
                {"Simfonijski Orkestar", "Izvođenje klasičnih remek-dela", "Sinagoga", "14.06.2026 19:00", "Concert", "0", "300"},

                {"Beogradski Sajam Knjiga", "Međunarodni sajam knjiga", "Beogradski Sajam", "25.10.2026 10:00", "Exhibition", "0", "0"},
                {"Izložba: Teslin Svet", "Interaktivna postavka o Nikoli Tesli", "Muzej Nikole Tesle", "15.06.2026 11:00", "Exhibition", "1", "150"},
                {"Noć Muzeja", "Besplatan ulaz uz studentski indeks", "Razne lokacije", "16.05.2026 17:00", "Exhibition", "0", "0"},

                {"Veciti Derbi: Partizan vs CZV", "Najveca utakmica srpskog fudbala", "Stadion JNA", "25.05.2026 19:00", "Sport", "1", "50000"},
                {"Basket 3x3: Studentski Dom", "Turnir u krugu doma Studenjak", "Studentski Dom", "18.05.2026 16:00", "Sport", "0", "0"},
                {"Turnir u malom fudbalu", "Humanitarni studentski turnir", "Djačko Igralište", "02.06.2026 17:30", "Sport", "0", "0"}
        };

        int lokalniIdBrojac = 1;
        for (String[] event : initialEvents) {
            ContentValues cv = new ContentValues();
            cv.put(COL_EVENT_SERVER_ID, "local_init_id_" + lokalniIdBrojac++);
            cv.put(COL_EVENT_NAME, event[0]);
            cv.put(COL_EVENT_DESCRIPTION, event[1]);
            cv.put(COL_EVENT_LOCATION, event[2]);
            cv.put(COL_EVENT_DATETIME, event[3]);
            cv.put(COL_EVENT_CATEGORY, event[4]);
            cv.put(COL_EVENT_PROMOTED, Integer.parseInt(event[5]));
            cv.put(COL_EVENT_CAPACITY, Integer.parseInt(event[6]));
            cv.put(COL_EVENT_ATTENDEES, 0);
            cv.put(COL_EVENT_AVG_RATING, 0.0);
            cv.put(COL_EVENT_RATINGS_COUNT, 0);

            db.insert(TABLE_EVENTS, null, cv);
        }
    }

    private Event createEventFromCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_ID));
        String naziv = cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_NAME));
        String opis = cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_DESCRIPTION));
        String lokacija = cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_LOCATION));
        String datumVreme = cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_DATETIME));
        String kategorija = cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_CATEGORY));
        int promoted = cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_PROMOTED));
        int kapacitet = cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_CAPACITY));
        int brojPrisutnih = cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_ATTENDEES));
        double prosecnaOcena = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_EVENT_AVG_RATING));
        int brojOcena = cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_RATINGS_COUNT));

        boolean isPromoted = (promoted == 1);

        int imageRes = R.drawable.festival;
        if (kategorija.equalsIgnoreCase("Party")) {
            imageRes = R.drawable.party;
        } else if (kategorija.equalsIgnoreCase("Concert")) {
            imageRes = R.drawable.concert;
        } else if (kategorija.equalsIgnoreCase("Exhibition")) {
            imageRes = R.drawable.exhibition;
        } else if (kategorija.toLowerCase().contains("stand-up") || kategorija.toLowerCase().contains("theater")) {
            imageRes = R.drawable.standup_theater;
        } else if (kategorija.equalsIgnoreCase("Sport")) {
            imageRes = R.drawable.sport;
        }

        return new Event(id, naziv, opis, lokacija, datumVreme, kategorija, imageRes,
                isPromoted, kapacitet, brojPrisutnih, prosecnaOcena, brojOcena);
    }

    public List<Event> getSortedEvents() {
        List<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_EVENTS + " ORDER BY " + COL_EVENT_PROMOTED + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(createEventFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public List<Event> getSortedEventsByCategory(String category) {
        List<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_CATEGORY + " = ? ORDER BY " + COL_EVENT_PROMOTED + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{category});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(createEventFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public List<Event> getInterestedEventsForUser(int userId) {
        List<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT e.* FROM " + TABLE_EVENTS + " e " +
                "INNER JOIN " + TABLE_ATTENDANCE + " a ON e." + COL_EVENT_ID + " = a." + COL_ATT_EVENT_ID +
                " WHERE a." + COL_ATT_USER_ID + " = ? AND a." + COL_ATT_PRESENCE + " = 'ZAINTERESOVAN'" +
                " ORDER BY e." + COL_EVENT_PROMOTED + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(createEventFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public List<Event> getAttendingEventsForUser(int userId) {
        List<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT e.* FROM " + TABLE_EVENTS + " e " +
                "INNER JOIN " + TABLE_ATTENDANCE + " a ON e." + COL_EVENT_ID + " = a." + COL_ATT_EVENT_ID +
                " WHERE a." + COL_ATT_USER_ID + " = ? AND a." + COL_ATT_PRESENCE + " = 'PRISUSTVUJE'";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(createEventFromCursor(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public String getUserAttendanceStatus(int userId, int eventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_ATT_PRESENCE + " FROM " + TABLE_ATTENDANCE +
                " WHERE " + COL_ATT_USER_ID + " = ? AND " + COL_ATT_EVENT_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId), String.valueOf(eventId)});

        String status = null;
        if (cursor != null && cursor.moveToFirst()) {
            status = cursor.getString(0);
            cursor.close();
        }
        return status;
    }

    public boolean setInterestedStatus(int userId, int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String trenutniStatus = getUserAttendanceStatus(userId, eventId);

        if (trenutniStatus == null) {
            ContentValues cv = new ContentValues();
            cv.put(COL_ATT_USER_ID, userId);
            cv.put(COL_ATT_EVENT_ID, eventId);
            cv.put(COL_ATT_PRESENCE, "ZAINTERESOVAN");
            long rezultat = db.insert(TABLE_ATTENDANCE, null, cv);
            return rezultat != -1;
        }
        return false;
    }

    public String setAttendingStatus(int userId, int eventId, boolean isPromoted, int kapacitet, int brojPrisutnih) {
        SQLiteDatabase db = this.getWritableDatabase();
        String trenutniStatus = getUserAttendanceStatus(userId, eventId);

        if ("PRISUSTVUJE".equals(trenutniStatus)) {
            return "ALREADY_ATTENDING";
        }
        if (isPromoted && (kapacitet - brojPrisutnih) <= 0) {
            return "NO_SPOTS";
        }

        db.beginTransaction();
        try {
            boolean uspeh;
            ContentValues cv = new ContentValues();
            cv.put(COL_ATT_PRESENCE, "PRISUSTVUJE");

            if ("ZAINTERESOVAN".equals(trenutniStatus)) {
                int rows = db.update(TABLE_ATTENDANCE, cv,
                        COL_ATT_USER_ID + " = ? AND " + COL_ATT_EVENT_ID + " = ?",
                        new String[]{String.valueOf(userId), String.valueOf(eventId)});
                uspeh = rows > 0;
            } else {
                cv.put(COL_ATT_USER_ID, userId);
                cv.put(COL_ATT_EVENT_ID, eventId);
                long rezultat = db.insert(TABLE_ATTENDANCE, null, cv);
                uspeh = rezultat != -1;
            }
            if (uspeh) {
                String upitZaUvecanje = "UPDATE " + TABLE_EVENTS +
                        " SET " + COL_EVENT_ATTENDEES + " = " + COL_EVENT_ATTENDEES + " + 1" +
                        " WHERE " + COL_EVENT_ID + " = ?";
                db.execSQL(upitZaUvecanje, new Object[]{eventId});

                db.setTransactionSuccessful();
                return "SUCCESS";
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
        return "ERROR";
    }


    public boolean insertOrUpdateEvent(String serverId, String naziv, String opis, String lokacija, String datumVreme,
                                       String kategorija, int promoted, int kapacitet, int brojPrisutnih, double averageRating, int ratingCount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        long result = 0;

        cv.put(COL_EVENT_SERVER_ID, serverId);
        cv.put(COL_EVENT_NAME, naziv);
        cv.put(COL_EVENT_DESCRIPTION, opis);
        cv.put(COL_EVENT_LOCATION, lokacija);
        cv.put(COL_EVENT_DATETIME, datumVreme);
        cv.put(COL_EVENT_CATEGORY, kategorija);
        cv.put(COL_EVENT_PROMOTED, promoted);
        cv.put(COL_EVENT_CAPACITY, kapacitet);
        cv.put(COL_EVENT_ATTENDEES, brojPrisutnih);
        cv.put(COL_EVENT_AVG_RATING, averageRating);
        cv.put(COL_EVENT_RATINGS_COUNT, ratingCount);

        // Provjeri da li event već postoji i da li je expired
        Cursor expiredCursor = db.rawQuery(
                "SELECT expired FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_SERVER_ID + " = ?",
                new String[]{serverId});
        int existingExpired = 0;
        boolean exists = false;
        if (expiredCursor != null && expiredCursor.moveToFirst()) {
            existingExpired = expiredCursor.getInt(0);
            exists = true;
            expiredCursor.close();
        }

        // Sačuvaj expired status — ne smijemo ga prepisati sa DEFAULT 0
        cv.put("expired", existingExpired);

        int rows = db.update(TABLE_EVENTS, cv, "server_id=?", new String[]{serverId});
        if (rows == 0) {
            result = db.insertWithOnConflict(TABLE_EVENTS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        }

        return result != -1;

    }

    public String insertRating(int userId, int eventId, int ratingValue) {
        SQLiteDatabase db = this.getWritableDatabase();

        String checkQuery = "SELECT 1 FROM " + TABLE_RATINGS + " WHERE " + COL_RATING_USER_ID + " = ? AND " + COL_RATING_EVENT_ID + " = ?";
        Cursor cursor = db.rawQuery(checkQuery, new String[]{String.valueOf(userId), String.valueOf(eventId)});
        if (cursor != null && cursor.moveToFirst()) {
            cursor.close();
            return "ALREADY_RATED";
        }
        if (cursor != null) cursor.close();

        db.beginTransaction();
        try {
            ContentValues cvRating = new ContentValues();
            cvRating.put(COL_RATING_USER_ID, userId);
            cvRating.put(COL_RATING_EVENT_ID, eventId);
            cvRating.put(COL_RATING_VALUE, ratingValue);
            long ratingResult = db.insert(TABLE_RATINGS, null, cvRating);

            if (ratingResult == -1) {
                return "ERROR";
            }

            String eventQuery = "SELECT " + COL_EVENT_AVG_RATING + ", " + COL_EVENT_RATINGS_COUNT +
                    " FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_ID + " = ?";
            Cursor eventCursor = db.rawQuery(eventQuery, new String[]{String.valueOf(eventId)});

            if (eventCursor != null && eventCursor.moveToFirst()) {
                double stariProsek = eventCursor.getDouble(0);
                int stariBrojOcena = eventCursor.getInt(1);
                eventCursor.close();

                int noviBrojOcena = stariBrojOcena + 1;
                double novaProsecnaOcena = ((stariProsek * stariBrojOcena) + ratingValue) / noviBrojOcena;

                novaProsecnaOcena = Math.round(novaProsecnaOcena * 100.0) / 100.0;
                ContentValues cvEvent = new ContentValues();
                cvEvent.put(COL_EVENT_AVG_RATING, novaProsecnaOcena);
                cvEvent.put(COL_EVENT_RATINGS_COUNT, noviBrojOcena);

                db.update(TABLE_EVENTS, cvEvent, COL_EVENT_ID + " = ?", new String[]{String.valueOf(eventId)});

                db.setTransactionSuccessful();
                return "SUCCESS";
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
        return "ERROR";
    }

    public void deleteAllEvents() {
        SQLiteDatabase db = this.getWritableDatabase();

        db.execSQL("DELETE FROM " + TABLE_EVENTS +
                " WHERE " + COL_EVENT_ID + " NOT IN (SELECT DISTINCT " + COL_ATT_EVENT_ID + " FROM " + TABLE_ATTENDANCE + ")" +
                " AND " + COL_EVENT_ID + " NOT IN (SELECT DISTINCT " + COL_RATING_EVENT_ID + " FROM " + TABLE_RATINGS + ")" +
                " AND expired = 0");
    }

    public void deleteEventsByCategory(String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.execSQL("PRAGMA foreign_keys = OFF;");
            db.delete(TABLE_EVENTS, COL_EVENT_CATEGORY + " = ? AND expired = 0", new String[]{category});
            db.execSQL("PRAGMA foreign_keys = ON;");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int getLocalEventIdByServerId(String serverId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_EVENT_ID + " FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_SERVER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{serverId});
        int id = -1;
        if (cursor != null && cursor.moveToFirst()) {
            id = cursor.getInt(0);
            cursor.close();
        }
        return id;
    }

    public String getServerEventIdByLocalId(int localId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_EVENT_SERVER_ID + " FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(localId)});
        String serverId = null;
        if (cursor != null && cursor.moveToFirst()) {
            serverId = cursor.getString(0);
            cursor.close();
        }
        return serverId;
    }
    public boolean saveOrUpdateUserFromServer(String serverId, String username, String email, String password, boolean isAdmin) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_SERVER_ID, serverId);
        cv.put(COL_USER_USERNAME, username);
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASSWORD, PasswordHasher.hashPassword(password));
        cv.put(COL_IS_ADMIN, isAdmin ? 1 : 0);

        int rows = db.update(TABLE_USERS, cv, COL_USER_USERNAME + " = ?", new String[]{username});

        if (rows == 0) {
            long result = db.insert(TABLE_USERS, null, cv);
            return result != -1;
        }

        return true;
    }

    public boolean updateCachedUserPassword(String username, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASSWORD, PasswordHasher.hashPassword(newPassword));

        int rows = db.update(TABLE_USERS, cv, COL_USER_USERNAME + " = ?", new String[]{username});
        return rows > 0;
    }

    public int getLocalUserIdByServerId(String serverId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS + " WHERE " + COL_SERVER_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{serverId});
        int id = -1;
        if (cursor != null && cursor.moveToFirst()) {
            id = cursor.getInt(0);
            cursor.close();
        }
        return id;
    }

    public void updateEventRating(int localEventId, double avgRating, int ratingsCount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_EVENT_AVG_RATING, avgRating);
        cv.put(COL_EVENT_RATINGS_COUNT, ratingsCount);
        db.update(TABLE_EVENTS, cv, COL_EVENT_ID + " = ?", new String[]{String.valueOf(localEventId)});
    }


    public int getEventIdByName(String eventName) {

        android.util.Log.e("DEBUG_EVENT", "Tražim događaj po imenu: " + eventName);

        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " + COL_EVENT_ID + " FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_NAME + " = ?";

        Cursor cursor =
                db.rawQuery(
                        query,
                        new String[]{eventName});
        int id = -1;
        if (cursor != null && cursor.moveToFirst()) {

            id = cursor.getInt(0);

            android.util.Log.e("DEBUG_EVENT", "Pronađen lokalni eventId = " + id);

            cursor.close();
        }
        else
        {
            android.util.Log.e("DEBUG_EVENT", "NIJE pronađen događaj za ime: " + eventName);
        }
        return id;
    }

    public long insertEvent(
            Event event,
            String serverId)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_SERVER_ID, serverId);
        values.put(COL_EVENT_NAME, event.getName());
        values.put(COL_EVENT_DESCRIPTION, event.getDescription());
        values.put(COL_EVENT_LOCATION, event.getLocation());
        values.put(COL_EVENT_DATETIME, event.getDateTime());
        values.put(COL_EVENT_CATEGORY, event.getCategory());
        values.put(COL_EVENT_PROMOTED, event.getIsPromoted() ? 1 : 0);
        values.put(COL_EVENT_CAPACITY, event.getCapacity());
        values.put(COL_EVENT_ATTENDEES, 0);
        values.put(COL_EVENT_AVG_RATING, 0.0);
        values.put(COL_EVENT_RATINGS_COUNT, 0);
        long id = db.insert(TABLE_EVENTS, null, values);
        android.util.Log.e("DEBUG_EVENT", "insertEvent() -> " + id);

        return id;
    }

    public void deleteEvent(int eventId)
    {
        SQLiteDatabase db =
                this.getWritableDatabase();

        db.delete(TABLE_EVENTS, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
    }
    private void deleteEventFromServer(String serverEventId)
    {
        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL("http://127.0.0.1:3000/events/" + serverEventId);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("DELETE");

                int responseCode = connection.getResponseCode();
                android.util.Log.e(
                        "DELETE_EVENT",
                        "response = " + responseCode);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            finally
            {
                if (connection != null)
                {
                    connection.disconnect();
                }
            }

        }).start();
    }


    public void deleteEventIfNobodyAttends(int eventId)
    {
        SQLiteDatabase db = this.getWritableDatabase();

        String query =
                "SELECT COUNT(*) FROM " + TABLE_ATTENDANCE +
                        " WHERE " + COL_ATT_EVENT_ID + " = ?" +
                        " AND " + COL_ATT_PRESENCE + " = 'PRISUSTVUJE'";

        Cursor c = db.rawQuery(query,
                new String[]{String.valueOf(eventId)});

        int brojPrisutnih = 0;

        if (c.moveToFirst()) {
            brojPrisutnih = c.getInt(0);
        }

        c.close();

        if (brojPrisutnih == 0) {
            db.delete(TABLE_RATINGS, COL_RATING_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
            db.delete(TABLE_ATTENDANCE, COL_ATT_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
            int rows = db.delete(TABLE_EVENTS, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
            android.util.Log.e("DELETE_EVENT", "Obrisano događaja = " + rows);
        }
    }


    public boolean isExpiredEvent(int eventId)
    {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_EVENTS, new String[]{"expired"}, COL_EVENT_ID + "=?",
                new String[]{String.valueOf(eventId)}, null, null, null);

        boolean expired = false;

        if (cursor.moveToFirst())
        {
            expired = cursor.getInt(0) == 1;
        }

        cursor.close();

        return expired;
    }

    public void markEventAsExpired(int eventId)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("expired", 1);
        db.update(TABLE_EVENTS, values, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
    }






}