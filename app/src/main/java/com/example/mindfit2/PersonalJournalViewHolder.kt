package com.example.mindfit2

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PersonalJournalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val dateText: TextView = itemView.findViewById(R.id.dateText)
    val bodyText: TextView = itemView.findViewById(R.id.bodyText)
}
