package com.example.intentdemonstration

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat

class DemoService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private val CHANNEL_ID = "MusicChannel"
    private var currentFileName = "Unknown Song"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action

        when (action) {
            "ACTION_START_NEW_FILE" -> {
                currentFileName = intent.getStringExtra("EXTRA_FILE_NAME") ?: "Unknown Song"
                intent.data?.let { playTrack(it) }
            }
            "ACTION_PLAY" -> resumeMusic()
            "ACTION_PAUSE" -> pauseMusic()
            "ACTION_PREV" -> restartMusic()
            "ACTION_NEXT", "ACTION_STOP_MUSIC" -> {
                stopMusic()
                stopSelf()
            }
        }

        return START_STICKY
    }

    private fun playTrack(uri: Uri) {
        stopMusic()
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@DemoService, uri)
                prepareAsync()
                setOnPreparedListener {
                    start()
                    showNotification()
                }
            }
        } catch (e: Exception) {
            Log.e("DemoService", "Error playing music", e)
        }
    }

    private fun pauseMusic() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            showNotification()
        }
    }

    private fun resumeMusic() {
        if (mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
            showNotification()
        }
    }

    private fun restartMusic() {
        mediaPlayer?.seekTo(0)
        resumeMusic()
    }

    private fun showNotification() {
        val isPlaying = mediaPlayer?.isPlaying == true

        val playPauseAction = if (isPlaying) "ACTION_PAUSE" else "ACTION_PLAY"
        val playPauseIcon = if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        val playPauseTitle = if (isPlaying) "Pause" else "Play"

        val prevIntent = PendingIntent.getService(this, 1, Intent(this, DemoService::class.java).setAction("ACTION_PREV"), PendingIntent.FLAG_IMMUTABLE)
        val playPauseIntent = PendingIntent.getService(this, 2, Intent(this, DemoService::class.java).setAction(playPauseAction), PendingIntent.FLAG_IMMUTABLE)
        val nextIntent = PendingIntent.getService(this, 3, Intent(this, DemoService::class.java).setAction("ACTION_NEXT"), PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Music Player")
            .setContentText("Now playing: $currentFileName")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, "Previous", prevIntent)
            .addAction(playPauseIcon, playPauseTitle, playPauseIntent)
            .addAction(android.R.drawable.ic_media_next, "Next", nextIntent)
            .build()

        startForeground(1, notification)
    }

    private fun stopMusic() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Music Player Channel",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopMusic()
    }
}