package com.example.myhabittrackerapp

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

// Data classes remain the same
data class MoodEntry(
    val id: String = UUID.randomUUID().toString(),
    val date: String,
    val time: String,
    val mood: String,
    val moodEmoji: String,
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class CalendarDay(
    val day: Int,
    val isCurrentMonth: Boolean,
    val date: String,
    val moodEntry: MoodEntry? = null,
    val isHeader: Boolean = false,
    val headerText: String = ""
)

class MoodFragment : Fragment() {

    // Updated view references
    private lateinit var currentDateText: TextView
    private lateinit var monthYearText: TextView
    private lateinit var previousMonthButton: ImageView
    private lateinit var nextMonthButton: ImageView
    private lateinit var calendarRecyclerView: RecyclerView
    private lateinit var happyButton: LinearLayout
    private lateinit var sadButton: LinearLayout
    private lateinit var neutralButton: LinearLayout
    private lateinit var angryButton: LinearLayout
    private lateinit var happyCard: CardView
    private lateinit var sadCard: CardView
    private lateinit var neutralCard: CardView
    private lateinit var angryCard: CardView
    private lateinit var notesEditText: EditText
    private lateinit var saveButton: Button
    private lateinit var moodHistoryRecyclerView: RecyclerView
    private lateinit var currentMoodIndicator: LinearLayout
    private lateinit var currentMoodEmoji: TextView
    private lateinit var currentMoodText: TextView

    private lateinit var calendarAdapter: CalendarAdapter
    private lateinit var moodHistoryAdapter: MoodHistoryAdapter
    private var moodEntries = mutableListOf<MoodEntry>()
    private var selectedMood: String? = null
    private var selectedMoodEmoji: String? = null
    private var currentCalendar = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            initializeViews(view)
            setupCurrentDate()
            setupMoodButtons()
            setupCalendar()
            loadMoodEntries()
            setupMoodHistory()
            updateCurrentMoodIndicator()
        } catch (e: Exception) {
            e.printStackTrace()
            if (isAdded) {
                Toast.makeText(requireContext(), "MoodFragment error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun initializeViews(view: View) {
        currentDateText = view.findViewById(R.id.current_date_text)
        monthYearText = view.findViewById(R.id.month_year_text)
        previousMonthButton = view.findViewById(R.id.previous_month_button)
        nextMonthButton = view.findViewById(R.id.next_month_button)
        calendarRecyclerView = view.findViewById(R.id.calendar_recycler_view)

        happyButton = view.findViewById(R.id.happy_button)
        sadButton = view.findViewById(R.id.sad_button)
        neutralButton = view.findViewById(R.id.neutral_button)
        angryButton = view.findViewById(R.id.angry_button)

        happyCard = view.findViewById(R.id.happy_card)
        sadCard = view.findViewById(R.id.sad_card)
        neutralCard = view.findViewById(R.id.neutral_card)
        angryCard = view.findViewById(R.id.angry_card)

        notesEditText = view.findViewById(R.id.notes_edit_text)
        saveButton = view.findViewById(R.id.save_button)
        moodHistoryRecyclerView = view.findViewById(R.id.mood_history_recycler_view)

        currentMoodIndicator = view.findViewById(R.id.current_mood_indicator)
        currentMoodEmoji = view.findViewById(R.id.current_mood_emoji)
        currentMoodText = view.findViewById(R.id.current_mood_text)
    }

    private fun setupCurrentDate() {
        val currentDate = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(Date())
        currentDateText.text = currentDate
    }

    private fun setupMoodButtons() {
        happyButton.setOnClickListener { selectMood("Happy", "😊", happyCard) }
        sadButton.setOnClickListener { selectMood("Sad", "😢", sadCard) }
        neutralButton.setOnClickListener { selectMood("Neutral", "😐", neutralCard) }
        angryButton.setOnClickListener { selectMood("Angry", "😠", angryCard) }

        saveButton.setOnClickListener {
            saveMoodEntry()
        }
    }

    private fun selectMood(mood: String, emoji: String, selectedCard: CardView) {
        selectedMood = mood
        selectedMoodEmoji = emoji

        // Reset all cards
        resetMoodCards()

        // Highlight selected card
        highlightMoodCard(selectedCard)

        Toast.makeText(requireContext(), "😊 Selected: $mood", Toast.LENGTH_SHORT).show()
    }

    private fun resetMoodCards() {
        val cards = listOf(happyCard, sadCard, neutralCard, angryCard)
        cards.forEach { card ->
            card.setCardBackgroundColor(resources.getColor(R.color.mood_card_background, null))
        }
    }

    private fun highlightMoodCard(card: CardView) {
        card.setCardBackgroundColor(resources.getColor(R.color.mood_card_selected, null))
    }

    private fun saveMoodEntry() {
        if (selectedMood == null || selectedMoodEmoji == null) {
            Toast.makeText(requireContext(), "Please select a mood", Toast.LENGTH_SHORT).show()
            return
        }

        val note = notesEditText.text.toString().trim()
        val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val currentDateFormatted = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val moodEntry = MoodEntry(
            date = currentDateFormatted,
            time = currentTime,
            mood = selectedMood!!,
            moodEmoji = selectedMoodEmoji!!,
            note = note.ifEmpty { selectedMood!! }
        )

        // Remove any existing entry for today
        moodEntries.removeAll { it.date == currentDateFormatted }

        // Add new entry
        moodEntries.add(0, moodEntry)
        saveMoodEntries()

        // Update UI
        moodHistoryAdapter.notifyDataSetChanged()
        updateCalendar()
        updateCurrentMoodIndicator()

        // Reset form
        resetForm()
        
        // Show success message
        Toast.makeText(requireContext(), "Mood saved successfully!", Toast.LENGTH_SHORT).show()
    }

    private fun updateCurrentMoodIndicator() {
        val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val todayMood = moodEntries.find { it.date == today }

        if (todayMood != null) {
            currentMoodIndicator.visibility = View.VISIBLE
            currentMoodEmoji.text = todayMood.moodEmoji
            currentMoodText.text = todayMood.mood
        } else {
            currentMoodIndicator.visibility = View.GONE
        }
    }

    private fun resetForm() {
        selectedMood = null
        selectedMoodEmoji = null
        notesEditText.setText("")
        resetMoodCards()
    }

    // Rest of the methods remain the same as your original code
    private fun setupCalendar() {
        calendarAdapter = CalendarAdapter { calendarDay ->
            calendarDay.moodEntry?.let { moodEntry ->
                showMoodDetails(moodEntry)
            }
        }

        val layoutManager = GridLayoutManager(requireContext(), 7)
        calendarRecyclerView.layoutManager = layoutManager
        calendarRecyclerView.adapter = calendarAdapter

        previousMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, -1)
            updateCalendar()
        }

        nextMonthButton.setOnClickListener {
            currentCalendar.add(Calendar.MONTH, 1)
            updateCalendar()
        }

        updateCalendar()
    }

    private fun updateCalendar() {
        val monthFormat = SimpleDateFormat("MMMM", Locale.getDefault())
        monthYearText.text = monthFormat.format(currentCalendar.time)

        // Generate calendar data
        val calendarDays = generateCalendarData()
        calendarAdapter.updateCalendar(calendarDays)
    }

    private fun generateCalendarData(): List<CalendarDay> {
        val calendarDays = mutableListOf<CalendarDay>()

        // Add day headers
        val dayHeaders = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
        dayHeaders.forEach { header ->
            calendarDays.add(CalendarDay(-1, true, "", null, true, header))
        }

        val calendar = Calendar.getInstance()
        calendar.time = currentCalendar.time
        calendar.set(Calendar.DAY_OF_MONTH, 1)

        // Get first day of week for this month (Monday = 0)
        val firstDayOfWeek = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Add empty cells for days before the first day of the month
        repeat(firstDayOfWeek) {
            calendarDays.add(CalendarDay(0, false, "", null))
        }

        // Add days of the month
        for (day in 1..daysInMonth) {
            calendar.set(Calendar.DAY_OF_MONTH, day)
            val dateString = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(calendar.time)
            val moodForDay = moodEntries.find { it.date == dateString }

            calendarDays.add(CalendarDay(day, true, dateString, moodForDay))
        }

        return calendarDays
    }

    private fun showMoodDetails(moodEntry: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("${moodEntry.moodEmoji} ${moodEntry.mood}")
            .setMessage("Date: ${moodEntry.date}\nTime: ${moodEntry.time}\n\nNote: ${moodEntry.note}")
            .setPositiveButton("OK", null)
            .setNegativeButton("Delete") { _, _ ->
                deleteMoodEntry(moodEntry)
            }
            .show()
    }

    private fun setupMoodHistory() {
        moodHistoryAdapter = MoodHistoryAdapter(moodEntries) { moodEntry ->
            showDeleteMoodDialog(moodEntry)
        }
        moodHistoryRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        moodHistoryRecyclerView.adapter = moodHistoryAdapter
    }

    private fun showDeleteMoodDialog(moodEntry: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                deleteMoodEntry(moodEntry)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteMoodEntry(moodEntry: MoodEntry) {
        moodEntries.remove(moodEntry)
        saveMoodEntries()
        moodHistoryAdapter.notifyDataSetChanged()
        updateCalendar()
        updateCurrentMoodIndicator()
        Toast.makeText(requireContext(), "Mood entry deleted", Toast.LENGTH_SHORT).show()
    }

    private fun saveMoodEntries() {
        val sharedPrefs = requireActivity().getSharedPreferences("mood_data", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = gson.toJson(moodEntries)
        sharedPrefs.edit().putString("mood_entries", json).apply()
    }

    private fun loadMoodEntries() {
        val sharedPrefs = requireActivity().getSharedPreferences("mood_data", Context.MODE_PRIVATE)
        val gson = Gson()
        val json = sharedPrefs.getString("mood_entries", null)

        if (json != null) {
            val type = object : TypeToken<MutableList<MoodEntry>>() {}.type
            moodEntries.clear()
            moodEntries.addAll(gson.fromJson(json, type) ?: mutableListOf())
        }
    }
}