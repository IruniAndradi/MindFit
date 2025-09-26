package com.example.mindfit2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class BreathingAdapter(
    private val items: List<BreathItem>,
    private val onStartClick: (BreathItem) -> Unit
) : RecyclerView.Adapter<BreathingAdapter.BreathViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BreathViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_breath_exercise, parent, false)
        return BreathViewHolder(view)
    }

    override fun onBindViewHolder(holder: BreathViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class BreathViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val image: ImageView = itemView.findViewById(R.id.breathImage)
        private val title: TextView = itemView.findViewById(R.id.breathTitle)
        private val startBtn: Button = itemView.findViewById(R.id.startButton)

        fun bind(item: BreathItem) {
            image.setImageResource(item.imageRes)
            title.text = item.title
            startBtn.setOnClickListener { onStartClick(item) }
        }
    }
}
