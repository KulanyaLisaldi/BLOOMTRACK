package com.example.myhabittrackerapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MoodHistoryAdapter(
    private val moodEntries: List<MoodEntry>,
    private val onDeleteClick: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodHistoryAdapter.MoodHistoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodHistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_history, parent, false)
        return MoodHistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodHistoryViewHolder, position: Int) {
        val moodEntry = moodEntries[position]
        holder.bind(moodEntry)
    }

    override fun getItemCount(): Int = moodEntries.size

    inner class MoodHistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val moodEmoji: TextView = itemView.findViewById(R.id.mood_emoji)
        private val moodDescription: TextView = itemView.findViewById(R.id.mood_description)
        private val moodDate: TextView = itemView.findViewById(R.id.mood_date)
        private val moodTime: TextView = itemView.findViewById(R.id.mood_time)
        private val deleteButton: ImageView = itemView.findViewById(R.id.delete_button)

        fun bind(moodEntry: MoodEntry) {
            moodEmoji.text = moodEntry.moodEmoji
            moodDescription.text = if (moodEntry.note.isNotEmpty()) moodEntry.note else moodEntry.mood
            moodDate.text = moodEntry.date
            moodTime.text = moodEntry.time

            deleteButton.setOnClickListener {
                onDeleteClick(moodEntry)
            }
        }
    }
}