
package com.example.smartgrocery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class MusicPlayerActivity extends AppCompatActivity {

    private TextView textMusicStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_music_player);

        Button buttonPlay = findViewById(R.id.buttonPlayMusic);
        Button buttonPause = findViewById(R.id.buttonPauseMusic);
        Button buttonStop = findViewById(R.id.buttonStopMusic);
        textMusicStatus = findViewById(R.id.textMusicStatus);

        // Request notification permission on Android 13 and later.
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    100
            );
        }

        buttonPlay.setOnClickListener(v -> {
            sendMusicCommand(MusicService.ACTION_PLAY);
            textMusicStatus.setText("Music playing");
        });

        buttonPause.setOnClickListener(v -> {
            sendMusicCommand(MusicService.ACTION_PAUSE);
            textMusicStatus.setText("Music paused");
        });

        buttonStop.setOnClickListener(v -> {
            sendMusicCommand(MusicService.ACTION_STOP);
            textMusicStatus.setText("Music stopped");
        });
    }

    private void sendMusicCommand(String action) {
        Intent intent = new Intent(this, MusicService.class);
        intent.setAction(action);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    && MusicService.ACTION_PLAY.equals(action)) {
                ContextCompat.startForegroundService(this, intent);
            } else {
                startService(intent);
            }
        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Could not control music: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
