package com.example.mindfit2

import android.os.Bundle
import android.content.Intent
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.widget.Toast
import java.util.*
import com.example.mindfit2.data.JournalDatabase
import com.example.mindfit2.data.MoodEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MoodTrackerActivity : AppCompatActivity() {
    
    private lateinit var backButton: ImageView
    private lateinit var titleText: TextView
    private lateinit var questionText: TextView
    private lateinit var moodButtonsContainer: RecyclerView
    private lateinit var viewAllButton: TextView
    private lateinit var calendarRecyclerView: RecyclerView
    private lateinit var monthYearText: TextView
    private lateinit var prevMonthButton: ImageView
    private lateinit var nextMonthButton: ImageView
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var calendarAdapter: CalendarAdapter
    private var calendarDays: MutableList<CalendarDay> = mutableListOf()
    private var selectedMoodEmoji: String? = null
    
    private val moodData = listOf(
        MoodItem("Awful", "😢", "#FFE5E5"),
        MoodItem("Bad", "😞", "#E8F5E8"),
        MoodItem("Neutral", "😐", "#E5F3FF"),
        MoodItem("Good", "😊", "#F0E5FF"),
        MoodItem("Great", "😄", "#FFE5CC"),
        MoodItem("Angry", "😠", "#FFE5E5")
    )
    
    private var currentCalendar = Calendar.getInstance()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_tracker)
        
        initViews()
        setupMoodButtons()
        setupCalendar()
        setupClickListeners()
        setupBottomNav()
    }

    private fun setupBottomNav() {
        bottomNav.selectedItemId = R.id.nav_mood
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_mood -> true // already here
                R.id.nav_home -> { startActivity(Intent(this, MainActivity::class.java)); true }
                R.id.nav_pray -> { startActivity(Intent(this, GuidedMeditationActivity::class.java)); true }
                R.id.nav_breathe -> {
                    startActivity(Intent(this, BreathingExercisesActivity::class.java))
                    true
                }
                R.id.nav_read -> {
                    startActivity(Intent(this, MoodHistoryActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
    
    private fun initViews() {
        backButton = findViewById(R.id.backButton)
        titleText = findViewById(R.id.titleText)
        questionText = findViewById(R.id.questionText)
        moodButtonsContainer = findViewById(R.id.moodButtonsContainer)
        viewAllButton = findViewById(R.id.viewAllButton)
        calendarRecyclerView = findViewById(R.id.calendarRecyclerView)
        monthYearText = findViewById(R.id.monthYearText)
        prevMonthButton = findViewById(R.id.prevMonthButton)
        nextMonthButton = findViewById(R.id.nextMonthButton)
        bottomNav = findViewById(R.id.bottomNav)
    }
    
    private fun setupMoodButtons() {
        val moodAdapter = MoodButtonAdapter(moodData) { mood ->
            onMoodSelected(mood)
            selectedMoodEmoji = mood.emoji
            // Also mark today's date immediately if we're viewing the current month
            val todayCal = Calendar.getInstance()
            val sameMonth = todayCal.get(Calendar.YEAR) == currentCalendar.get(Calendar.YEAR) &&
                    todayCal.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH)
            if (sameMonth) {
                val today = todayCal.get(Calendar.DAY_OF_MONTH)
                // Find the adapter position for today's day
                val pos = calendarDays.indexOfFirst { it.isCurrentMonth && it.day == today }
                if (pos >= 0) {
                    val day = calendarDays[pos]
                    calendarDays[pos] = day.copy(moodEmoji = mood.emoji)
                    calendarAdapter.notifyItemChanged(pos)
                    // Persist today selection
                    saveMood(todayCal.get(Calendar.YEAR), todayCal.get(Calendar.MONTH), today, mood.emoji)
                }
            }
        }
        moodButtonsContainer.layoutManager = GridLayoutManager(this, 3)
        moodButtonsContainer.adapter = moodAdapter
    }
    
    private fun setupCalendar() {
        updateCalendarDisplay()
        calendarDays = generateCalendarDays()
        // Load persisted moods for this month
        loadMonthMoods()
        calendarAdapter = CalendarAdapter(calendarDays) { position, date ->
            onDateSelected(position, date)
        }
        calendarRecyclerView.layoutManager = GridLayoutManager(this, 7)
        calendarRecyclerView.adapter = calendarAdapter
    }
    
    private fun setupClickListeners() {
        backButton.setOnClickListener {
            finish()
        }
        
        viewAllButton.setOnClickListener {
            startActivity(Intent(this, MoodHistoryActivity::class.java))
        }
        
        prevMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            updateCalendarDisplay()
            updateCalendarAdapter()
            loadMonthMoods()
        }
        
        nextMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            updateCalendarDisplay()
            updateCalendarAdapter()
            loadMonthMoods()
        }
    }
    
    private fun updateCalendarDisplay() {
        val monthNames = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val month = monthNames[currentCalendar.get(Calendar.MONTH)]
        val year = currentCalendar.get(Calendar.YEAR)
        monthYearText.text = "$month, $year"
    }
    
    private fun updateCalendarAdapter() {
        calendarDays = generateCalendarDays()
        calendarAdapter.updateDays(calendarDays)
    }
    
    private fun generateCalendarDays(): MutableList<CalendarDay> {
        val days = mutableListOf<CalendarDay>()
        val calendar = currentCalendar.clone() as Calendar
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        
        val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        
        // Add empty days for proper alignment
        repeat(firstDayOfWeek) {
            days.add(CalendarDay(0, false, null))
        }
        
        // Add actual days
        for (day in 1..daysInMonth) {
            val hasMood = day == 20 // Example: day 20 has a mood entry
            val moodEmoji = if (hasMood) "😊" else null
            days.add(CalendarDay(day, true, moodEmoji))
        }
        
        return days
    }
    
    private fun onMoodSelected(mood: MoodItem) {
        // Handle mood selection - save to database, update UI, etc.
        // You can add your mood tracking logic here
    }
    
    private fun onDateSelected(position: Int, date: CalendarDay) {
        // Require a selected mood first
        if (selectedMoodEmoji == null) {
            Toast.makeText(this, "Select a mood first", Toast.LENGTH_SHORT).show()
            return
        }
        // Apply to the tapped day
        if (position in calendarDays.indices && date.isCurrentMonth && date.day > 0) {
            calendarDays[position] = date.copy(moodEmoji = selectedMoodEmoji)
            calendarAdapter.notifyItemChanged(position)
            // Persist selection for the tapped date
            saveMood(
                currentCalendar.get(Calendar.YEAR),
                currentCalendar.get(Calendar.MONTH),
                date.day,
                selectedMoodEmoji!!
            )
        }
    }

    private fun loadMonthMoods() {
        val year = currentCalendar.get(Calendar.YEAR)
        val month = currentCalendar.get(Calendar.MONTH)
        CoroutineScope(Dispatchers.IO).launch {
            val list = JournalDatabase.get(this@MoodTrackerActivity).moodDao().getMonth(year, month)
            // Map day->emoji
            val map = list.associateBy({ it.day }, { it.emoji })
            // Merge into UI list
            for (i in calendarDays.indices) {
                val d = calendarDays[i]
                if (d.isCurrentMonth && d.day > 0) {
                    val em = map[d.day]
                    if (em != null) calendarDays[i] = d.copy(moodEmoji = em)
                }
            }
            launch(Dispatchers.Main) { calendarAdapter.notifyDataSetChanged() }
        }
    }

    private fun saveMood(year: Int, month: Int, day: Int, emoji: String) {
        CoroutineScope(Dispatchers.IO).launch {
            JournalDatabase.get(this@MoodTrackerActivity)
                .moodDao()
                .upsert(MoodEntry(year = year, month = month, day = day, emoji = emoji))
        }
    }
}

data class MoodItem(
    val name: String,
    val emoji: String,
    val backgroundColor: String
)

data class CalendarDay(
    val day: Int,
    val isCurrentMonth: Boolean,
    val moodEmoji: String?
)
