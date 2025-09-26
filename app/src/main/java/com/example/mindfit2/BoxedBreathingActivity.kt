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

class BoxedBreathingActivity : AppCompatActivity() {

    private lateinit var backButton: ImageView
    private lateinit var titleText: TextView
    private lateinit var phaseText: TextView
    private lateinit var playButton: ImageView
    private lateinit var pauseButton: ImageView
    private lateinit var stopButton: ImageView
    private lateinit var videoView: android.widget.VideoView
    private lateinit var card: ConstraintLayout
    private lateinit var bottomNav: BottomNavigationView

    private var animatorSet: AnimatorSet? = null
    private var isPaused: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_boxed_breathing)

        backButton = findViewById(R.id.backButton)
        titleText = findViewById(R.id.titleText)
        phaseText = findViewById(R.id.phaseText)
        playButton = findViewById(R.id.playButton)
        pauseButton = findViewById(R.id.pauseButton)
        stopButton = findViewById(R.id.stopButton)
        videoView = findViewById(R.id.videoView)
        card = findViewById(R.id.cardArea)
        bottomNav = findViewById(R.id.bottomNav)

        titleText.text = "Breathing Exercises"
        phaseText.text = "4s INHALE"

        backButton.setOnClickListener { finish() }

        bottomNav.selectedItemId = R.id.nav_breathe

        playButton.setOnClickListener { startOrResumeVideo() }
        pauseButton.setOnClickListener { pauseVideo() }

        stopButton.setOnClickListener { stopAndReset() }
    }

    private fun startOrResumeVideo() {
        if (videoView.isPlaying) return
        if (this@BoxedBreathingActivity.isPaused) {
            videoView.start()
            this@BoxedBreathingActivity.isPaused = false
            return
        }
        val resId = resources.getIdentifier("boxed_breathing_32s", "raw", packageName)
        if (resId != 0) {
            val uri = android.net.Uri.parse("android.resource://$packageName/$resId")
            videoView.setVideoURI(uri)
            videoView.setOnCompletionListener { phaseText.text = "Done" }
            videoView.start()
        } else {
            phaseText.text = "Video missing"
        }
    }

    private fun pauseVideo() {
        if (videoView.isPlaying) {
            videoView.pause()
            this@BoxedBreathingActivity.isPaused = true
        }
    }

    private fun stopAndReset() {
        animatorSet?.cancel()
        if (videoView.isPlaying) videoView.stopPlayback()
        videoView.resume()
        this@BoxedBreathingActivity.isPaused = false
        phaseText.text = "4s INHALE"
    }

    override fun onDestroy() {
        super.onDestroy()
        animatorSet?.cancel()
    }
}
