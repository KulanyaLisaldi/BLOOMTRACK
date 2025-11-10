package com.example.myhabittrackerapp

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class CalendarAdapter(
    private val onDayClick: (CalendarDay) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    private var calendarDays = listOf<CalendarDay>()
    private val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

    fun updateCalendar(days: List<CalendarDay>) {
        calendarDays = days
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
        private val dayText: TextView = itemView.findViewById(R.id.day_text)

        fun bind(calendarDay: CalendarDay) {
            when {
                calendarDay.isHeader -> {
                    // Header row
                    dayText.text = calendarDay.headerText
                    dayText.setTextColor(ContextCompat.getColor(itemView.context, R.color.gray))
                    dayText.textSize = 12f
                    dayText.typeface = Typeface.DEFAULT_BOLD
                    dayText.background = null
                    itemView.setOnClickListener(null)
                }
                calendarDay.day == 0 -> {
                    // Empty cell
                    dayText.text = ""
                    dayText.background = null
                    itemView.setOnClickListener(null)
                }
                calendarDay.moodEntry != null -> {
                    // Day with mood
                    dayText.text = calendarDay.moodEntry.moodEmoji
                    dayText.textSize = 20f
                    dayText.typeface = Typeface.DEFAULT

                    if (calendarDay.date == today) {
                        dayText.background = ContextCompat.getDrawable(itemView.context, R.drawable.calendar_today_background)
                    } else {
                        dayText.background = ContextCompat.getDrawable(itemView.context, R.drawable.calendar_day_background)
                    }

                    itemView.setOnClickListener { onDayClick(calendarDay) }
                }
                else -> {
                    // Regular day
                    dayText.text = calendarDay.day.toString()
                    dayText.setTextColor(ContextCompat.getColor(itemView.context, R.color.black))
                    dayText.textSize = 16f
                    dayText.typeface = Typeface.DEFAULT

                    if (calendarDay.date == today) {
                        dayText.background = ContextCompat.getDrawable(itemView.context, R.drawable.calendar_today_background)
                        dayText.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))
                    } else {
                        dayText.background = ContextCompat.getDrawable(itemView.context, R.drawable.calendar_day_background)
                    }

                    itemView.setOnClickListener(null)
                }
            }
        }
    }
}