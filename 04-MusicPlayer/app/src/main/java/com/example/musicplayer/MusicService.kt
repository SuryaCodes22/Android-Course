package com.example.musicplayer

import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.os.IBinder
import android.util.Log
import android.widget.Toast

class MusicService : Service() {

    private lateinit var mediaPlayer: MediaPlayer
    private var isStarted = false

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        mediaPlayer = MediaPlayer.create(this, R.raw.background_music)
        mediaPlayer.isLooping = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (isStarted) {
            Log.d("MusicService", "Music is already playing!")
        } else {
            mediaPlayer.start()
            Toast.makeText(this, "Background Music Started", Toast.LENGTH_SHORT).show()
            isStarted = true
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        if (mediaPlayer.isPlaying) {
            mediaPlayer.stop()
        }
        mediaPlayer.release()
        isStarted = false
        Toast.makeText(this, "Background Music Stopped", Toast.LENGTH_SHORT).show()
    }
}