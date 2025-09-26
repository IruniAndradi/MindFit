package com.example.mindfit2

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.content.Intent
import android.widget.Toast

class BreathingExercisesActivity : AppCompatActivity() {

    private lateinit var backButton: ImageView
    private lateinit var titleText: TextView
    private lateinit var recycler: RecyclerView
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_breathing_exercises)

        backButton = findViewById(R.id.backButton)
        titleText = findViewById(R.id.titleText)
        recycler = findViewById(R.id.breathRecycler)
        bottomNav = findViewById(R.id.bottomNav)

        titleText.text = "Breathing Exercises"

        backButton.setOnClickListener { finish() }

        setupList()
        setupBottomNav()
    }

    private fun setupList() {
        val items = listOf(
            BreathItem(R.drawable.breath_type_1, "Stress and Anxiety Relief"),
            BreathItem(R.drawable.breath_type_2, "Breath in an Out"),
            BreathItem(R.drawable.breath_type_3, "Boxed Breathing")
        )
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = BreathingAdapter(items) { item ->
            when (item.imageRes) {
                R.drawable.breath_type_1 -> {
                    Toast.makeText(this, "Opening Stress & Anxiety", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, StressAnxietyBreathingActivity::class.java))
                }
                R.drawable.breath_type_3 -> {
                    Toast.makeText(this, "Opening Boxed Breathing", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, BoxedBreathingActivity::class.java))
                }
                R.drawable.breath_type_2 -> {
                    Toast.makeText(this, "Opening Breath In-Out", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, InOutBreathingActivity::class.java))
                }
                else -> {
                    // Fallback by title text (robust to case)
                    when {
                        item.title.contains("anxiety", ignoreCase = true) -> startActivity(Intent(this, StressAnxietyBreathingActivity::class.java))
                        item.title.contains("boxed", ignoreCase = true) -> startActivity(Intent(this, BoxedBreathingActivity::class.java))
                        item.title.contains("breath", ignoreCase = true) -> startActivity(Intent(this, InOutBreathingActivity::class.java))
                        else -> Toast.makeText(this, "Starting ${item.title}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun setupBottomNav() {
        bottomNav.selectedItemId = R.id.nav_breathe
        bottomNav.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_mood -> { startActivity(Intent(this, MoodTrackerActivity::class.java)); true }
                R.id.nav_read -> { startActivity(Intent(this, MoodHistoryActivity::class.java)); true }
                R.id.nav_breathe -> true
                R.id.nav_home -> { startActivity(Intent(this, MainActivity::class.java)); true }
                R.id.nav_pray -> { startActivity(Intent(this, GuidedMeditationActivity::class.java)); true }
                else -> false
            }
        }
    }
}

data class BreathItem(val imageRes: Int, val title: String)
