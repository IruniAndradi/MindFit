package com.example.mindfit2

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
class MoodButtonAdapter(
    private val moodList: List<MoodItem>,
    private val onMoodClick: (MoodItem) -> Unit
) : RecyclerView.Adapter<MoodButtonAdapter.MoodViewHolder>() {

    private var selectedIndex: Int = RecyclerView.NO_POSITION

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_button, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moodList[position]
        holder.bind(mood, position == selectedIndex)
    }

    override fun getItemCount(): Int = moodList.size

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val moodCard: MaterialCardView = itemView.findViewById(R.id.moodCard)
        private val moodText: TextView = itemView.findViewById(R.id.moodText)
        private val moodEmoji: TextView = itemView.findViewById(R.id.moodEmoji)

        fun bind(mood: MoodItem, isSelected: Boolean) {
            moodText.text = mood.name
            moodEmoji.text = mood.emoji
            
            // Set background color
            try {
                moodCard.setCardBackgroundColor(Color.parseColor(mood.backgroundColor))
            } catch (e: IllegalArgumentException) {
                moodCard.setCardBackgroundColor(Color.parseColor("#F5F5F5"))
            }

            // Selection visual: purple stroke when selected
            if (isSelected) {
                moodCard.strokeColor = Color.parseColor("#744D83")
                moodCard.strokeWidth = 4
            } else {
                moodCard.strokeWidth = 0
            }

            moodCard.setOnClickListener {
                val prev = selectedIndex
                selectedIndex = bindingAdapterPosition
                if (prev != RecyclerView.NO_POSITION) notifyItemChanged(prev)
                notifyItemChanged(selectedIndex)
                onMoodClick(mood)
            }
        }
    }
}
