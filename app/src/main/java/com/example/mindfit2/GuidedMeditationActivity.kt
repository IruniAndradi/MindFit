package com.example.mindfit2

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.widget.ImageView
import android.content.Intent
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.widget.ProgressBar
import android.widget.Toast

class GuidedMeditationActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var currentTrackIndex: Int = -1
    private val handler = Handler(Looper.getMainLooper())

    private data class TrackUI(
        val playId: Int,
        val progressId: Int,
        val rawName: String
    )

    private val tracks by lazy {
        listOf(
            TrackUI(R.id.play1, R.id.progress1, "med_stress_relief"),
            TrackUI(R.id.play2, R.id.progress2, "med_calm_mind"),
            TrackUI(R.id.play3, R.id.progress3, "med_anxiety_release")
        )
    }

    private val progressUpdater = object : Runnable {
        override fun run() {
            val idx = currentTrackIndex
            val mp = mediaPlayer
            if (idx >= 0 && mp != null) {
                val progressBar = findViewById<ProgressBar>(tracks[idx].progressId)
                val duration = mp.duration.takeIf { it > 0 } ?: 1
                val position = mp.currentPosition
                progressBar.max = duration
                progressBar.progress = position
                handler.postDelayed(this, 500)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guided_meditation)

        // Header back
        findViewById<ImageView>(R.id.backButton).setOnClickListener { finish() }

        // Bottom navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_pray
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, MainActivity::class.java)); true }
                R.id.nav_mood -> { startActivity(Intent(this, MoodTrackerActivity::class.java)); true }
                R.id.nav_breathe -> { startActivity(Intent(this, BreathingExercisesActivity::class.java)); true }
                R.id.nav_read -> { startActivity(Intent(this, MoodHistoryActivity::class.java)); true }
                else -> false
            }
        }

        // Wire play buttons
        tracks.forEachIndexed { index, t ->
            val playView = findViewById<ImageView>(t.playId)
            val progress = findViewById<ProgressBar>(t.progressId)
            progress.progress = 0
            progress.max = 100
            playView.setOnClickListener { onPlayClicked(index) }
        }
    }

    private fun onPlayClicked(index: Int) {
        // Same track toggle play/pause
        if (currentTrackIndex == index && mediaPlayer != null) {
            togglePlayPause(index)
            return
        }

        // Switching tracks
        stopPlayback(resetIcon = true)

        val rawName = tracks[index].rawName
        val resId = resources.getIdentifier(rawName, "raw", packageName)
        if (resId == 0) {
            Toast.makeText(this, "Audio missing: $rawName", Toast.LENGTH_SHORT).show()
            return
        }

        mediaPlayer = MediaPlayer.create(this, resId).apply {
            setOnCompletionListener {
                // Reset icon and progress on completion
                findViewById<ImageView>(tracks[index].playId).setImageResource(R.drawable.ic_play)
                findViewById<ProgressBar>(tracks[index].progressId).apply {
                    progress = 0
                }
                currentTrackIndex = -1
                handler.removeCallbacks(progressUpdater)
            }
            start()
        }
        currentTrackIndex = index
        findViewById<ImageView>(tracks[index].playId).setImageResource(R.drawable.ic_pause)
        handler.post(progressUpdater)
    }

    private fun togglePlayPause(index: Int) {
        val mp = mediaPlayer ?: return
        val playView = findViewById<ImageView>(tracks[index].playId)
        if (mp.isPlaying) {
            mp.pause()
            playView.setImageResource(R.drawable.ic_play)
            handler.removeCallbacks(progressUpdater)
        } else {
            mp.start()
            playView.setImageResource(R.drawable.ic_pause)
            handler.post(progressUpdater)
        }
    }

    private fun stopPlayback(resetIcon: Boolean) {
        mediaPlayer?.let { mp ->
            try {
                mp.stop()
            } catch (_: Exception) {}
            mp.release()
        }
        mediaPlayer = null
        handler.removeCallbacks(progressUpdater)
        if (resetIcon && currentTrackIndex >= 0) {
            val idx = currentTrackIndex
            findViewById<ImageView>(tracks[idx].playId).setImageResource(R.drawable.ic_play)
            findViewById<ProgressBar>(tracks[idx].progressId).progress = 0
        }
        currentTrackIndex = -1
    }

    override fun onPause() {
        super.onPause()
        // Pause playback when leaving the screen
        if (mediaPlayer?.isPlaying == true && currentTrackIndex >= 0) {
            togglePlayPause(currentTrackIndex)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopPlayback(resetIcon = false)
    }
}
