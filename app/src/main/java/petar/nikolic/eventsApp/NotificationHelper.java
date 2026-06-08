package petar.nikolic.eventsApp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.content.ContextCompat;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationHelper {

    public static final String CHANNEL_ID = "exclusive_channel";

    public static void createNotificationChannel(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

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

            manager.createNotificationChannel(channel);
        }
    }

    public static void showNewEventNotification(
            Context context,
            String eventName) {

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(
                                "Novi ekskluzivni događaj")
                        .setContentText(
                                eventName +
                                        " - imaš 5 minuta da se prijaviš!")
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true);

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(context);

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {

            manager.notify(1, builder.build());

        }
    }

    public static void showExpiredNotification(
            Context context)
    {
        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(
                                "Prozor za prijavu je zatvoren")
                        .setContentText(
                                "Isteklo je vreme za prijavu")
                        .setPriority(
                                NotificationCompat.PRIORITY_HIGH);

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(context);

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED)
        {
            manager.notify(1, builder.build());
        }
    }

    public static void updateCountdownNotification(
            Context context,
            String eventName,
            long remainingMillis)
    {
        long totalSeconds = remainingMillis / 1000;

        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        String timeString =
                String.format("%02d:%02d",
                        minutes,
                        seconds);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(
                        context,
                        CHANNEL_ID)
                        .setSmallIcon(R.mipmap.ic_launcher)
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
                        .setOnlyAlertOnce(true);

        NotificationManagerCompat manager =
                NotificationManagerCompat.from(context);

        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED)
        {
            manager.notify(1, builder.build());
        }
    }

}