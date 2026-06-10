package petar.nikolic.eventsApp;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import org.json.JSONObject;
import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import android.os.Looper;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Random;



public class ExclusiveEventService extends Service {

    private final IBinder binder = new LocalBinder();
    private static final long EVENT_INTERVAL = 1440 * 60 * 1000;
    private static final long REGISTRATION_WINDOW = 300 * 1000;
    private Handler handler;
    public class LocalBinder extends Binder {
        public ExclusiveEventService getService() {
            return ExclusiveEventService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        android.util.Log.e("geng", "SERVICE POKRENUT");
        handler = new Handler();
        handler.post(eventRunnable);
    }

    private final Runnable eventRunnable = new Runnable() {

        @Override
        public void run() {
            createExclusiveEvent();
            handler.postDelayed(this, EVENT_INTERVAL);
        }

    };

    private void createExclusiveEvent() {
        android.util.Log.e("geng", "createExclusiveEvent pozvan");
        Thread networkThread = new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL("http://127.0.0.1:3000/events");

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
                connection.setRequestProperty("Accept", "application/json");
                connection.setDoOutput(true);
                connection.setDoInput(true);

                JSONObject jsonObject = new JSONObject();

                String eventName = "Exclusive Event " + System.currentTimeMillis();

                Random random = new Random();

                jsonObject.put("name", eventName);

                jsonObject.put("description", "Ekskluzivni dogadjaj");

                String[] locations = {
                        "Novi Sad",
                        "Beograd",
                        "Nis",
                        "Kragujevac",
                        "Subotica"
                };

                String location = locations[random.nextInt(locations.length)];

                jsonObject.put("location", location);

                String[] categories = {
                        "Party",
                        "Concert",
                        "Sport",
                        "Stand-Up & Theater",
                        "Festival",
                        "Exhibition"
                };

                String category = categories[random.nextInt(categories.length)];

                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.DAY_OF_MONTH, random.nextInt(30) + 1);
                calendar.set(Calendar.HOUR_OF_DAY, 10 + random.nextInt(13));
                calendar.set(Calendar.MINUTE, random.nextInt(60));
                SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
                String eventTime = formatter.format(calendar.getTime());
                jsonObject.put("eventTime", eventTime);
                jsonObject.put("category", category);
                jsonObject.put("promoted", false);
                jsonObject.put("capacity", 0);

                android.util.Log.e("geng", jsonObject.toString());


                DataOutputStream os = new DataOutputStream(connection.getOutputStream());

                os.writeBytes(jsonObject.toString());
                os.flush();
                os.close();

                int responseCode = connection.getResponseCode();
                android.util.Log.e("geng", "Response code = " + responseCode);
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED)
                {
                    java.io.BufferedReader reader =
                            new java.io.BufferedReader(
                                    new java.io.InputStreamReader(
                                            connection.getInputStream()));

                    StringBuilder responseBuilder = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null)
                    {
                        responseBuilder.append(line);
                    }

                    reader.close();

                    android.util.Log.e("DEBUG_EVENT", "Server response = " + responseBuilder);
                    JSONObject responseJson = new JSONObject(responseBuilder.toString());
                    String serverEventId = responseJson.getString("_id");
                    android.util.Log.e("DEBUG_EVENT", "serverEventId = " + serverEventId);
                    DatabaseHelper dbHelper = new DatabaseHelper(ExclusiveEventService.this);
                    int imageRes;

                    switch (category)
                    {
                        case "Concert":
                            imageRes = R.drawable.concert;
                            break;

                        case "Sport":
                            imageRes = R.drawable.sport;
                            break;

                        case "Stand-Up & Theater":
                            imageRes = R.drawable.standup_theater;
                            break;

                        case "Festival":
                            imageRes = R.drawable.festival;
                            break;

                        case "Exhibition":
                            imageRes = R.drawable.exhibition;
                            break;

                        default:
                            imageRes = R.drawable.party;
                            break;
                    }

                    Event event =
                            new Event(
                                    eventName,
                                    "Ekskluzivni dogadjaj",
                                    location,
                                    eventTime,
                                    category,
                                    imageRes,
                                    false,
                                    0);

                    long localId = dbHelper.insertEvent(event, serverEventId);
                    android.util.Log.e("DEBUG_EVENT", "localEventId = " + localId);
                    Handler mainHandler = new Handler(Looper.getMainLooper());

                    mainHandler.post(() -> {

                        NotificationHelper.showNewEventNotification(ExclusiveEventService.this, eventName);

                        getSharedPreferences(
                                "exclusive_event",
                                MODE_PRIVATE)
                                .edit()
                                .putString(
                                        "eventName",
                                        eventName)
                                .putLong(
                                        "expirationTime",
                                        System.currentTimeMillis()
                                                + REGISTRATION_WINDOW)
                                .apply();

                        startCountdown(eventName);

                    });
                }
            }
            catch (Exception e) {
                e.printStackTrace();
            }
            finally {

                if (connection != null) {

                    connection.disconnect();

                }

            }
        });
        networkThread.start();

    }

    private void startCountdown(String eventName)
    {
        Handler countdownHandler =
                new Handler(Looper.getMainLooper());

        long endTime =
                System.currentTimeMillis()
                        + REGISTRATION_WINDOW;

        Runnable runnable = new Runnable()
        {
            @Override
            public void run()
            {
                long remaining = endTime - System.currentTimeMillis();
                if (remaining > 0)
                {
                    NotificationHelper.updateCountdownNotification(ExclusiveEventService.this, eventName, remaining);
                    countdownHandler.postDelayed(this, 1000);
                }
                else
                {
                    DatabaseHelper dbHelper = new DatabaseHelper(ExclusiveEventService.this);
                    String eventName =
                            getSharedPreferences(
                                    "exclusive_event",
                                    MODE_PRIVATE)
                                    .getString(
                                            "eventName",
                                            "");

                    int eventId = dbHelper.getEventIdByName(eventName);
                    SharedPreferences prefs =
                            getSharedPreferences(
                                    "user_data",
                                    MODE_PRIVATE);
                    String username = prefs.getString("username", "");
                    int localUserId = dbHelper.getUserIdByUsername(username);
                    String status = dbHelper.getUserAttendanceStatus(localUserId, eventId);
                    android.util.Log.e("EXCLUSIVE_EVENT", "status = " + status);
                    dbHelper.markEventAsExpired(eventId);
                    android.util.Log.e("EXCLUSIVE_EVENT", "Dogadjaj zakljucan");
                    boolean expired = dbHelper.isExpiredEvent(eventId);

                    android.util.Log.e("EXCLUSIVE_EVENT", "expired = " + expired);
                    Intent expiredIntent = new Intent("EVENT_EXPIRED");
                    expiredIntent.putExtra("eventId", eventId);
                    sendBroadcast(expiredIntent);


                    NotificationHelper.showExpiredNotification(ExclusiveEventService.this);
                }
            }
        };
        countdownHandler.post(runnable);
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

}