package com.example.mindfit2

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.content.Intent
import android.widget.Toast
import java.util.Calendar
import com.example.mindfit2.data.JournalDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MoodHistoryActivity : AppCompatActivity() {

    private lateinit var backButton: ImageView
    private lateinit var titleText: TextView
    private lateinit var sectionTitle: TextView
    private lateinit var monthYearText: TextView
    private lateinit var prevMonthButton: ImageView
    private lateinit var nextMonthButton: ImageView
    private lateinit var calendarRecyclerView: RecyclerView
    private lateinit var bottomNav: BottomNavigationView

    private var currentCalendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_history)

        initViews()
        setupCalendar()
        setupClicks()
        setupBottomNav()
    }

    private fun setupBottomNav() {
        // Highlight the smile (mood) icon even on the history screen
        bottomNav.selectedItemId = R.id.nav_mood
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_read -> true // history section
                R.id.nav_mood -> {
                    startActivity(Intent(this, MoodTrackerActivity::class.java))
                    true
                }
                R.id.nav_home -> { startActivity(Intent(this, MainActivity::class.java)); true }
                R.id.nav_pray -> { startActivity(Intent(this, GuidedMeditationActivity::class.java)); true }
                R.id.nav_breathe -> {
                    startActivity(Intent(this, BreathingExercisesActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun initViews() {
        backButton = findViewById(R.id.backButton)
        titleText = findViewById(R.id.titleText)
        sectionTitle = findViewById(R.id.sectionTitle)
        monthYearText = findViewById(R.id.monthYearText)
        prevMonthButton = findViewById(R.id.prevMonthButton)
        nextMonthButton = findViewById(R.id.nextMonthButton)
        calendarRecyclerView = findViewById(R.id.calendarRecyclerView)
        bottomNav = findViewById(R.id.bottomNav)

        titleText.text = "Mood Tracker"
        sectionTitle.text = "Mood History"
    }

    private fun setupCalendar() {
        updateCalendarHeader()
        calendarRecyclerView.layoutManager = GridLayoutManager(this, 7)
        // Start with empty month structure
        val base = generateEmptyMonth()
        val adapter = CalendarAdapter(base) { _, _ -> }
        calendarRecyclerView.adapter = adapter
        // Load real moods from DB
        loadMonthInto(base, adapter)
    }

    private fun setupClicks() {
        backButton.setOnClickListener { finish() }
        prevMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            refreshCalendar()
        }
        nextMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            refreshCalendar()
        }
    }

    private fun refreshCalendar() {
        updateCalendarHeader()
        val base = generateEmptyMonth()
        val adapter = CalendarAdapter(base) { _, _ -> }
        calendarRecyclerView.adapter = adapter
        loadMonthInto(base, adapter)
    }

    private fun updateCalendarHeader() {
        val monthNames = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val month = monthNames[currentCalendar.get(Calendar.MONTH)]
        val year = currentCalendar.get(Calendar.YEAR)
        monthYearText.text = "$month, $year"
    }

    // Build empty month scaffolding
    private fun generateEmptyMonth(): MutableList<CalendarDay> {
        val days = mutableListOf<CalendarDay>()
        val calendar = currentCalendar.clone() as Calendar
        calendar.set(Calendar.DAY_OF_MONTH, 1)

        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        repeat(firstDayOfWeek) { days.add(CalendarDay(0, false, null)) }
        for (d in 1..daysInMonth) {
            days.add(CalendarDay(d, true, null))
        }
        return days
    }

    // Overlay real moods from Room and refresh adapter
    private fun loadMonthInto(days: MutableList<CalendarDay>, adapter: CalendarAdapter) {
        val year = currentCalendar.get(Calendar.YEAR)
        val month = currentCalendar.get(Calendar.MONTH)
        CoroutineScope(Dispatchers.IO).launch {
            val list = JournalDatabase.get(this@MoodHistoryActivity).moodDao().getMonth(year, month)
            val map = list.associateBy({ it.day }, { it.emoji })
            for (i in days.indices) {
                val d = days[i]
                if (d.isCurrentMonth && d.day > 0) {
                    val em = map[d.day]
                    if (em != null) days[i] = d.copy(moodEmoji = em)
                }
            }
            launch(Dispatchers.Main) { adapter.updateDays(days) }
        }
    }
}
