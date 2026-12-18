package com.example.smartgrocery;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;

public class MusicService extends Service {

    public static final String ACTION_PLAY =
            "com.example.smartgrocery.ACTION_PLAY";
    public static final String ACTION_PAUSE =
            "com.example.smartgrocery.ACTION_PAUSE";
    public static final String ACTION_STOP =
            "com.example.smartgrocery.ACTION_STOP";

    private static final String CHANNEL_ID = "grocery_music_channel";
    private static final int NOTIFICATION_ID = 501;

    private MediaPlayer mediaPlayer;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_PLAY : intent.getAction();

        if (ACTION_PLAY.equals(action)) {
            startPlayback();
        } else if (ACTION_PAUSE.equals(action)) {
            pausePlayback();
        } else if (ACTION_STOP.equals(action)) {
            stopPlayback();
        }

        return START_NOT_STICKY;
    }

    private void startPlayback() {
        // Promote the service before starting playback.
        ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                buildNotification("Playing music"),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        );

        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(
                        getApplicationContext(),
                        R.raw.grocery_music
                );

                if (mediaPlayer == null) {
                    stopPlayback();
                    return;
                }

                mediaPlayer.setLooping(true);
            }

            if (!mediaPlayer.isPlaying()) {
                mediaPlayer.start();
            }

            updateNotification("Playing music");

        } catch (IllegalStateException e) {
            stopPlayback();
        }
    }

    private void pausePlayback() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }

        updateNotification("Music paused");
    }

    private void stopPlayback() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        ServiceCompat.stopForeground(
                this,
                ServiceCompat.STOP_FOREGROUND_REMOVE
        );

        stopSelf();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Grocery Music",
                    NotificationManager.IMPORTANCE_LOW
            );

            channel.setDescription("Background music playback controls");

            NotificationManager manager =
                    getSystemService(NotificationManager.class);

            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Notification buildNotification(String status) {
        Intent openPlayer = new Intent(this, MusicPlayerActivity.class);

        PendingIntent contentIntent = PendingIntent.getActivity(
                this,
                1,
                openPlayer,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        Intent pauseIntent = new Intent(this, MusicService.class);
        pauseIntent.setAction(ACTION_PAUSE);

        PendingIntent pausePendingIntent = PendingIntent.getService(
                this,
                2,
                pauseIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        Intent stopIntent = new Intent(this, MusicService.class);
        stopIntent.setAction(ACTION_STOP);

        PendingIntent stopPendingIntent = PendingIntent.getService(
                this,
                3,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_media_play)
                        .setContentTitle("Smart Grocery Music")
                        .setContentText(status)
                        .setContentIntent(contentIntent)
                        .setOnlyAlertOnce(true)
                        .setOngoing(true)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .addAction(
                                android.R.drawable.ic_media_pause,
                                "Pause",
                                pausePendingIntent
                        )
                        .addAction(
                                android.R.drawable.ic_delete,
                                "Stop",
                                stopPendingIntent
                        );

        return builder.build();
    }

    private void updateNotification(String status) {
        NotificationManager manager =
                getSystemService(NotificationManager.class);

        if (manager != null && mediaPlayer != null) {
            manager.notify(NOTIFICATION_ID, buildNotification(status));
        }
    }

    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
