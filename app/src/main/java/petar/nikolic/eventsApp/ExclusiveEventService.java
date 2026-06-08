package petar.nikolic.eventsApp;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import org.json.JSONObject;
import java.io.DataOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import android.os.Looper;



public class ExclusiveEventService extends Service {

    private final IBinder binder = new LocalBinder();

    private static final long EVENT_INTERVAL = 2 * 60 * 1000;
    private static final long REGISTRATION_WINDOW = 30 * 1000;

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

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json;charset=UTF-8");

                connection.setRequestProperty(
                        "Accept",
                        "application/json");

                connection.setDoOutput(true);
                connection.setDoInput(true);

                JSONObject jsonObject = new JSONObject();

                String eventName =
                        "Exclusive Event "
                                + System.currentTimeMillis();

                jsonObject.put("name", eventName);

                jsonObject.put(
                        "description",
                        "Ekskluzivni dogadjaj");

                jsonObject.put(
                        "location",
                        "Novi Sad");

                jsonObject.put(
                        "eventTime",
                        "20.06.2026 20:00");

                jsonObject.put(
                        "category",
                        "Party");

                jsonObject.put(
                        "promoted",
                        false);

                jsonObject.put(
                        "capacity",
                        0);

                android.util.Log.e(
                        "geng",
                        jsonObject.toString());


                DataOutputStream os =
                        new DataOutputStream(
                                connection.getOutputStream());

                os.writeBytes(jsonObject.toString());
                os.flush();
                os.close();

                int responseCode =
                        connection.getResponseCode();

                android.util.Log.e(
                        "geng",
                        "Response code = " + responseCode);


                if (responseCode == HttpURLConnection.HTTP_OK) {

                    Handler mainHandler =
                            new Handler(Looper.getMainLooper());



                    mainHandler.post(() -> {

                        NotificationHelper.showNewEventNotification(
                                ExclusiveEventService.this,
                                eventName);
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
                long remaining =
                        endTime - System.currentTimeMillis();

                if (remaining > 0)
                {
                    NotificationHelper.updateCountdownNotification(
                            ExclusiveEventService.this,
                            eventName,
                            remaining);

                    countdownHandler.postDelayed(
                            this,
                            1000);
                }
                else
                {
                    NotificationHelper.showExpiredNotification(
                            ExclusiveEventService.this);
                }
            }
        };
        countdownHandler.post(runnable);
    }

}