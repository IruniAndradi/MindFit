package com.example.mindfit2

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class CalendarAdapter(
    private var calendarDays: MutableList<CalendarDay>,
    private val onDateClick: (Int, CalendarDay) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    fun updateDays(newDays: MutableList<CalendarDay>) {
        this.calendarDays = newDays
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return CalendarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        val calendarDay = calendarDays[position]
        holder.bind(calendarDay)
    }

    override fun getItemCount(): Int = calendarDays.size

    inner class CalendarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val dayCard: MaterialCardView = itemView.findViewById(R.id.dayCard)
        private val dayText: TextView = itemView.findViewById(R.id.dayText)
        private val moodIndicator: TextView = itemView.findViewById(R.id.moodIndicator)

        fun bind(calendarDay: CalendarDay) {
            if (calendarDay.isCurrentMonth && calendarDay.day > 0) {
                dayText.text = calendarDay.day.toString()
                dayText.visibility = View.VISIBLE
                
                if (calendarDay.moodEmoji != null) {
                    moodIndicator.text = calendarDay.moodEmoji
                    moodIndicator.visibility = View.VISIBLE
                    dayCard.setCardBackgroundColor(Color.parseColor("#E8D5FF"))
                } else {
                    moodIndicator.visibility = View.GONE
                    dayCard.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
                }
                
                dayCard.setOnClickListener {
                    onDateClick(bindingAdapterPosition, calendarDay)
                }
            } else {
                dayText.visibility = View.INVISIBLE
                moodIndicator.visibility = View.GONE
                dayCard.setCardBackgroundColor(Color.TRANSPARENT)
                dayCard.setOnClickListener(null)
            }
        }
    }
}
