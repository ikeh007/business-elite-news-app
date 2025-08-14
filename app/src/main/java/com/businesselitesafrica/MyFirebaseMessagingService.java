package com.businesselitesafrica;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.net.URL;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        // Default notification values
        String title = "Business Elites Africa";
        String body = "You have a new update";
        String url = null;
        String imageUrl = null;

        // If notification payload exists, override defaults
        if (remoteMessage.getNotification() != null) {
            title = remoteMessage.getNotification().getTitle();
            body = remoteMessage.getNotification().getBody();
        }

        // If data payload exists, override with data values if present
        if (remoteMessage.getData().size() > 0) {
            if (remoteMessage.getData().containsKey("title")) {
                title = remoteMessage.getData().get("title");
            }
            if (remoteMessage.getData().containsKey("body")) {
                body = remoteMessage.getData().get("body");
            }
            if (remoteMessage.getData().containsKey("url")) {
                url = remoteMessage.getData().get("url");
            }
            if (remoteMessage.getData().containsKey("image")) {
                imageUrl = remoteMessage.getData().get("image");
            }
        }

        showNotification(title, body, url, imageUrl);
    }

    private void showNotification(String title, String body, String url, String imageUrl) {
        Intent intent;

        // Decide which Activity to open on notification click
        if (url != null && !url.isEmpty()) {
            intent = new Intent(this, PostDetailsActivity.class);
            intent.putExtra("url", url);
        } else {
            intent = new Intent(this, MainActivity.class);
        }

        // Set flags to avoid multiple instances and to clear top activities
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        // Create PendingIntent for notification click
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Create or get notification channel (required on Android O+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "news_channel",
                    "News Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        // Large icon shown alongside title/body (usually app logo or thumbnail)
        Bitmap largeIconBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.bealogo);

        // Build base notification without image first
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "news_channel")
                .setSmallIcon(R.drawable.bea1)       // Small icon in status bar
                .setContentTitle(title)                   // Notification title
                .setContentText(body)                     // Notification message
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)                      // Dismiss on click
                .setContentIntent(pendingIntent)         // Click action
                .setLargeIcon(largeIconBitmap);           // Large icon visible beside title/body

        if (imageUrl != null && !imageUrl.isEmpty()) {
            // Download image on background thread to avoid blocking UI
            new Thread(() -> {
                try {
                    URL urlObj = new URL(imageUrl);
                    Bitmap bigPicture = BitmapFactory.decodeStream(urlObj.openConnection().getInputStream());

                    // Set BigPictureStyle to show full image
                    NotificationCompat.BigPictureStyle bigPictureStyle = new NotificationCompat.BigPictureStyle()
                            .bigPicture(bigPicture)
                            .setSummaryText(body); // Optionally show body below image

                    // Update notification builder with big picture style
                    builder.setStyle(bigPictureStyle);

                } catch (Exception e) {
                    e.printStackTrace();
                }

                // Show the notification (unique ID using current time)
                NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                int notificationId = (int) System.currentTimeMillis();
                if (manager != null) {
                    manager.notify(notificationId, builder.build());
                }
            }).start();

        } else {
            // No image case, just show the notification immediately
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            int notificationId = (int) System.currentTimeMillis();
            if (manager != null) {
                manager.notify(notificationId, builder.build());
            }
        }
    }
}
