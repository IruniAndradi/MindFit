package com.example.mindfit2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // New card buttons
        findViewById<MaterialCardView>(R.id.cardMood).setOnClickListener {
            startActivity(Intent(this, MoodTrackerActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardBreathe).setOnClickListener {
            startActivity(Intent(this, BreathingExercisesActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardMeditation).setOnClickListener {
            startActivity(Intent(this, GuidedMeditationActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardJournal).setOnClickListener {
            startActivity(Intent(this, PersonalJournalActivity::class.java))
        }

        // Bottom navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_mood -> { startActivity(Intent(this, MoodTrackerActivity::class.java)); true }
                R.id.nav_breathe -> { startActivity(Intent(this, BreathingExercisesActivity::class.java)); true }
                R.id.nav_pray -> { startActivity(Intent(this, GuidedMeditationActivity::class.java)); true }
                R.id.nav_read -> { startActivity(Intent(this, MoodHistoryActivity::class.java)); true }
                else -> false
            }
        }
    }
}
