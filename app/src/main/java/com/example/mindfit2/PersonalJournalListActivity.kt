package com.example.mindfit2

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.content.Intent
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mindfit2.data.JournalDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PersonalJournalListActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_personal_journal_list)

        // Back
        findViewById<ImageView>(R.id.backButton).setOnClickListener { finish() }

        // Recycler setup
        val recycler = findViewById<RecyclerView>(R.id.journalRecycler)
        val adapter = PersonalJournalAdapter(emptyList())
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        // Load from Room
        CoroutineScope(Dispatchers.IO).launch {
            val entries = JournalDatabase.get(this@PersonalJournalListActivity).journalDao().getAll()
            launch(Dispatchers.Main) { adapter.update(entries) }
        }

        // Bottom nav
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_read
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, MainActivity::class.java)); true }
                R.id.nav_mood -> { startActivity(Intent(this, MoodTrackerActivity::class.java)); true }
                R.id.nav_pray -> { startActivity(Intent(this, GuidedMeditationActivity::class.java)); true }
                R.id.nav_breathe -> { startActivity(Intent(this, BreathingExercisesActivity::class.java)); true }
                R.id.nav_read -> true
                else -> false
            }
        }
    }
}
