package com.example.mindfit2

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.bottomnavigation.BottomNavigationView

class StressAnxietyBreathingActivity : AppCompatActivity() {

    private lateinit var backButton: ImageView
    private lateinit var titleText: TextView
    private lateinit var phaseText: TextView
    private lateinit var playButton: ImageView
    private lateinit var pauseButton: ImageView
    private lateinit var stopButton: ImageView
    private lateinit var videoView: android.widget.VideoView
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var card: ConstraintLayout

    private var animatorSet: AnimatorSet? = null
    private var isPaused: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stress_anxiety_breathing)

        backButton = findViewById(R.id.backButton)
        titleText = findViewById(R.id.titleText)
        phaseText = findViewById(R.id.phaseText)
        playButton = findViewById(R.id.playButton)
        pauseButton = findViewById(R.id.pauseButton)
        stopButton = findViewById(R.id.stopButton)
        videoView = findViewById(R.id.videoView)
        bottomNav = findViewById(R.id.bottomNav)
        card = findViewById(R.id.cardArea)

        titleText.text = "Stress & Anxiety Relief"
        phaseText.text = "4s HOLD"

        backButton.setOnClickListener { finish() }

        // Keep bottom nav consistent but not interactive for now
        bottomNav.selectedItemId = R.id.nav_breathe

        playButton.setOnClickListener { startOrResumeVideo() }

        pauseButton.setOnClickListener { pauseVideo() }

        stopButton.setOnClickListener { stopAndReset() }
    }

    private fun startOrResumeVideo() {
        val resId = resources.getIdentifier("stress_anxiety_32s", "raw", packageName)
        if (videoView.isPlaying) return
        if (this@StressAnxietyBreathingActivity.isPaused) {
            videoView.start()
            this@StressAnxietyBreathingActivity.isPaused = false
            return
        }
        if (resId != 0) {
            val uri = android.net.Uri.parse("android.resource://$packageName/$resId")
            videoView.setVideoURI(uri)
            videoView.setOnCompletionListener {
                phaseText.text = "Done"
            }
            videoView.start()
        } else {
            phaseText.text = "Video missing"
        }
    }

    private fun pauseVideo() {
        if (videoView.isPlaying) {
            videoView.pause()
            this@StressAnxietyBreathingActivity.isPaused = true
        }
    }

    private fun stopAndReset() {
        animatorSet?.cancel()
        if (videoView.isPlaying) videoView.stopPlayback()
        videoView.resume()
        this@StressAnxietyBreathingActivity.isPaused = false
        phaseText.text = "4s HOLD"
    }

    override fun onDestroy() {
        super.onDestroy()
        animatorSet?.cancel()
    }
}
