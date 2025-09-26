package com.example.mindfit2

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.example.mindfit2.data.JournalDatabase
import com.example.mindfit2.data.JournalEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PersonalJournalActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_personal_journal)

        // Header back
        findViewById<ImageView>(R.id.backButton).setOnClickListener { finish() }

        val input = findViewById<EditText>(R.id.journalInput)
        val save = findViewById<com.google.android.material.button.MaterialButton>(R.id.saveButton)
        save.setOnClickListener {
            val text = input.text?.toString()?.trim().orEmpty()
            if (text.isEmpty()) {
                Toast.makeText(this, "Nothing to save", Toast.LENGTH_SHORT).show()
            } else {
                // Save to Room on IO thread, then navigate
                CoroutineScope(Dispatchers.IO).launch {
                    JournalDatabase.get(this@PersonalJournalActivity)
                        .journalDao()
                        .insert(JournalEntry(text = text, timestamp = System.currentTimeMillis()))
                    launch(Dispatchers.Main) {
                        Toast.makeText(this@PersonalJournalActivity, "Saved", Toast.LENGTH_SHORT).show()
                        val intent = android.content.Intent(this@PersonalJournalActivity, PersonalJournalListActivity::class.java)
                        startActivity(intent)
                        input.text?.clear()
                    }
                }
            }
        }

        // Bottom navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_read
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(android.content.Intent(this, MainActivity::class.java)); true }
                R.id.nav_mood -> { startActivity(android.content.Intent(this, MoodTrackerActivity::class.java)); true }
                R.id.nav_breathe -> { startActivity(android.content.Intent(this, BreathingExercisesActivity::class.java)); true }
                R.id.nav_read -> true
                else -> false
            }
        }
    }
}
