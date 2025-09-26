package com.example.mindfit2

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mindfit2.data.JournalEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PersonalJournalAdapter(
    private var items: List<JournalEntry>
) : RecyclerView.Adapter<PersonalJournalViewHolder>() {

    private val fmt = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PersonalJournalViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_journal_entry, parent, false)
        return PersonalJournalViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: PersonalJournalViewHolder, position: Int) {
        val item = items[position]
        holder.dateText.text = fmt.format(Date(item.timestamp))
        holder.bodyText.text = item.text
    }

    fun update(newItems: List<JournalEntry>) {
        items = newItems
        notifyDataSetChanged()
    }
}
