package petar.nikolic.eventsApp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.Manifest;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class NotificationHelper {

    public static final String CHANNEL_ID = "exclusive_channel";

    private static PendingIntent createPendingIntent(
            Context context,
            String eventName)
    {
        DatabaseHelper dbHelper = new DatabaseHelper(context);

        int eventId = dbHelper.getEventIdByName(eventName);

        android.util.Log.e(
                "DEBUG_PENDING",
                "eventName = " + eventName);

        android.util.Log.e(
                "DEBUG_PENDING",
                "eventId = " + eventId);

        SharedPreferences prefs =
                context.getSharedPreferences(
                        "user_data",
                        Context.MODE_PRIVATE);

        String userId =
                prefs.getString(
                        "userId",
                        "");

        String username =
                prefs.getString(
                        "username",
                        "");

        String email =
                prefs.getString(
                        "email",
                        "");

        boolean isAdmin =
                prefs.getBoolean(
                        "isAdmin",
                        false);

        int localUserId =
                dbHelper.getUserIdByUsername(
                        username);

        android.util.Log.e(
                "DEBUG_PENDING",
                "userId = " + userId);

        android.util.Log.e(
                "DEBUG_PENDING",
                "username = " + username);

        android.util.Log.e(
                "DEBUG_PENDING",
                "localUserId = " + localUserId);

        Intent intent =
                new Intent(
                        context,
                        EventDetailsActivity.class);

        intent.putExtra(
                "eventId",
                eventId);

        intent.putExtra(
                "userId",
                userId);

        intent.putExtra(
                "username",
                username);

        intent.putExtra(
                "email",
                email);

        intent.putExtra(
                "isAdmin",
                isAdmin);

        intent.putExtra(
                "localUserId",
                localUserId);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        return PendingIntent.getActivity(
                context,
                1,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void createNotificationChannel(
            Context context)
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        {
            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Exclusive Events",
                            NotificationManager.IMPORTANCE_HIGH);

            channel.setDescription(
                    "Notifications for exclusive events");

            NotificationManager manager =
                    context.getSystemService(
                            NotificationManager.class);

            manager.createNotificationChannel(
                    channel);
        }
    }

    public static void showNewEventNotification(
            Context context,
            String eventName)
    {
        PendingIntent pendingIntent =
                createPendingIntent(
                        context,
                        eventName);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID)
                        .setSmallIcon(
                                R.mipmap.ic_launcher)
                        .setContentTitle(
                                "Novi ekskluzivni događaj")
                        .setContentText(
                                eventName +
                                        " - imaš 5 minuta da se prijaviš!")
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(
                                                eventName
                                                        + "\nImaš 5 minuta da se prijaviš."))
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(
                                pendingIntent)
                        .setAutoCancel(
                                true);

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(
                        context);

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED)
        {
            manager.notify(
                    1,
                    builder.build());
        }
    }

    public static void updateCountdownNotification(
            Context context,
            String eventName,
            long remainingMillis)
    {
        long totalSeconds =
                remainingMillis / 1000;

        long minutes =
                totalSeconds / 60;

        long seconds =
                totalSeconds % 60;

        String timeString =
                String.format(
                        "%02d:%02d",
                        minutes,
                        seconds);

        PendingIntent pendingIntent =
                createPendingIntent(
                        context,
                        eventName);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID)
                        .setSmallIcon(
                                R.mipmap.ic_launcher)
                        .setContentTitle(
                                "Novi ekskluzivni događaj")
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(
                                                eventName
                                                        + "\n\nPreostalo vrijeme:\n"
                                                        + timeString))
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH)
                        .setOnlyAlertOnce(
                                true)
                        .setContentIntent(
                                pendingIntent)
                        .setAutoCancel(
                                true);

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(
                        context);

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED)
        {
            manager.notify(
                    1,
                    builder.build());
        }
    }

    public static void showExpiredNotification(
            Context context)
    {
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID)
                        .setSmallIcon(
                                R.mipmap.ic_launcher)
                        .setContentTitle(
                                "Prozor za prijavu je zatvoren")
                        .setContentText(
                                "Isteklo je vreme za prijavu")
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH);

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(
                        context);

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED)
        {
            manager.notify(
                    1,
                    builder.build());
        }
    }
}