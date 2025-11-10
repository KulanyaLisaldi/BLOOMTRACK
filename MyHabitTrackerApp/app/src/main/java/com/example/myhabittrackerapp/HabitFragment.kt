package com.example.myhabittrackerapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class HabitFragment : Fragment() {

    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var addHabitFab: FloatingActionButton
    private lateinit var emptyStateContainer: LinearLayout
    private lateinit var habitsCount: TextView

    private lateinit var habitAdapter: HabitAdapter
    private var habitsList = mutableListOf<Habit>()

    private val sizeTypes = arrayOf("ML", "L", "Minutes", "Hours", "Times", "Kg", "Grams", "Pages", "Km")
    private val habitTypes = arrayOf("Health", "Fitness", "Learning", "Work", "Personal", "Social", "Other")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habit, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            initializeViews(view)
            setupRecyclerView()
            setupClickListeners()
            loadHabits()
        } catch (e: Exception) {
            e.printStackTrace()
            // Show error message if fragment initialization fails
            if (isAdded) {
                Toast.makeText(requireContext(), "HabitFragment error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun initializeViews(view: View) {
        habitsRecyclerView = view.findViewById(R.id.habits_recycler_view)
        addHabitFab = view.findViewById(R.id.add_habit_fab)
        emptyStateContainer = view.findViewById(R.id.empty_state_container)
        habitsCount = view.findViewById(R.id.habits_count)
    }

    private fun setupRecyclerView() {
        habitAdapter = HabitAdapter(habitsList) { habit, action ->
            when (action) {
                "check" -> toggleHabitCompletion(habit)
                "edit" -> showEditHabitDialog(habit)
                "delete" -> showDeleteHabitDialog(habit)
            }
        }
        habitsRecyclerView.layoutManager = LinearLayoutManager(context)
        habitsRecyclerView.adapter = habitAdapter
    }

    private fun setupClickListeners() {
        addHabitFab.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun toggleHabitCompletion(habit: Habit) {
        try {
            // Store the previous state for comparison
            val previousState = habit.isCompleted
            val newState = !habit.isCompleted
            
            // Update the habit state
            habit.isCompleted = newState
            
            // Find the position of this habit in the list
            val position = habitsList.indexOf(habit)
            
            // Use post() to ensure RecyclerView is not in layout/scrolling state
            habitsRecyclerView.post {
                try {
                    if (position >= 0) {
                        // Use specific item update for better performance
                        habitAdapter.notifyItemChanged(position)
                    } else {
                        // Fallback to full refresh if position not found
                        habitAdapter.notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Final fallback - try to refresh the entire list
                    try {
                        habitAdapter.notifyDataSetChanged()
                    } catch (e2: Exception) {
                        e2.printStackTrace()
                        // If all else fails, just log the error
                    }
                }
            }
            
            // Save the updated habits
            saveHabits()
            
            // Refresh home fragment progress if available
            try {
                val mainActivity = activity as? MainActivity
                mainActivity?.let { activity ->
                    // Find the home fragment and refresh its progress
                    val homeFragment = activity.supportFragmentManager.findFragmentByTag("HOME") as? HomeFragment
                    homeFragment?.refreshProgress()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Ignore errors in progress refresh
            }
            
            // Show appropriate message
            if (isAdded) {
                val message = if (newState) {
                    "Great job! Habit completed!"
                } else {
                    "Habit marked as incomplete"
                }
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
            if (isAdded) {
                Toast.makeText(requireContext(), "Error updating habit: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        
        val nameEditText = dialogView.findViewById<EditText>(R.id.habit_name_edit_text)
        val sizeEditText = dialogView.findViewById<EditText>(R.id.habit_size_edit_text)
        val sizeTypeSpinner = dialogView.findViewById<Spinner>(R.id.size_type_spinner)
        val habitTypeSpinner = dialogView.findViewById<Spinner>(R.id.habit_type_spinner)

        // Setup spinners
        val sizeTypeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, sizeTypes)
        sizeTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        sizeTypeSpinner.adapter = sizeTypeAdapter

        val habitTypeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, habitTypes)
        habitTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        habitTypeSpinner.adapter = habitTypeAdapter

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val size = sizeEditText.text.toString().trim()
                val sizeType = sizeTypes[sizeTypeSpinner.selectedItemPosition]
                val habitType = habitTypes[habitTypeSpinner.selectedItemPosition]

                if (name.isNotEmpty() && size.isNotEmpty()) {
                    val newHabit = Habit(
                        name = name,
                        size = size,
                        sizeType = sizeType,
                        habitType = habitType
                    )
                    habitsList.add(newHabit)
                    
                    // Use post() to ensure RecyclerView is not in layout/scrolling state
                    habitsRecyclerView.post {
                        try {
                            habitAdapter.notifyItemInserted(habitsList.size - 1)
                        } catch (e: Exception) {
                            e.printStackTrace()
                            habitAdapter.notifyDataSetChanged()
                        }
                    }
                    
                    saveHabits()
                    updateEmptyState()
                    updateHabitsCount()
                    Toast.makeText(requireContext(), "Habit added successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        
        val nameEditText = dialogView.findViewById<EditText>(R.id.habit_name_edit_text)
        val sizeEditText = dialogView.findViewById<EditText>(R.id.habit_size_edit_text)
        val sizeTypeSpinner = dialogView.findViewById<Spinner>(R.id.size_type_spinner)
        val habitTypeSpinner = dialogView.findViewById<Spinner>(R.id.habit_type_spinner)

        // Pre-fill with existing values
        nameEditText.setText(habit.name)
        sizeEditText.setText(habit.size)

        // Setup spinners
        val sizeTypeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, sizeTypes)
        sizeTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        sizeTypeSpinner.adapter = sizeTypeAdapter

        val habitTypeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, habitTypes)
        habitTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        habitTypeSpinner.adapter = habitTypeAdapter

        // Set current selections
        val sizeTypeIndex = sizeTypes.indexOf(habit.sizeType)
        if (sizeTypeIndex >= 0) sizeTypeSpinner.setSelection(sizeTypeIndex)
        
        val habitTypeIndex = habitTypes.indexOf(habit.habitType)
        if (habitTypeIndex >= 0) habitTypeSpinner.setSelection(habitTypeIndex)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val size = sizeEditText.text.toString().trim()
                val sizeType = sizeTypes[sizeTypeSpinner.selectedItemPosition]
                val habitType = habitTypes[habitTypeSpinner.selectedItemPosition]

                if (name.isNotEmpty() && size.isNotEmpty()) {
                    habit.name = name
                    habit.size = size
                    habit.sizeType = sizeType
                    habit.habitType = habitType
                    
                    // Use post() to ensure RecyclerView is not in layout/scrolling state
                    val position = habitsList.indexOf(habit)
                    habitsRecyclerView.post {
                        try {
                            if (position >= 0) {
                                habitAdapter.notifyItemChanged(position)
                            } else {
                                habitAdapter.notifyDataSetChanged()
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            habitAdapter.notifyDataSetChanged()
                        }
                    }
                    
                    saveHabits()
                    Toast.makeText(requireContext(), "Habit updated successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
    }

    private fun showDeleteHabitDialog(habit: Habit) {
        try {
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Habit")
                .setMessage("Are you sure you want to delete '${habit.name}'?")
                .setPositiveButton("Delete") { _, _ ->
                    try {
                        val position = habitsList.indexOf(habit)
                        habitsList.remove(habit)
                        
                        // Use post() to ensure RecyclerView is not in layout/scrolling state
                        habitsRecyclerView.post {
                            try {
                                if (position >= 0) {
                                    habitAdapter.notifyItemRemoved(position)
                                    habitAdapter.notifyItemRangeChanged(position, habitsList.size)
                                } else {
                                    habitAdapter.notifyDataSetChanged()
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                habitAdapter.notifyDataSetChanged()
                            }
                        }
                        
                        saveHabits()
                        updateEmptyState()
                        updateHabitsCount()
                        Toast.makeText(requireContext(), "Habit deleted successfully!", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        if (isAdded) {
                            Toast.makeText(requireContext(), "Error deleting habit: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        } catch (e: Exception) {
            e.printStackTrace()
            if (isAdded) {
                Toast.makeText(requireContext(), "Error showing delete dialog: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveHabits() {
        try {
            val sharedPrefs = requireActivity().getSharedPreferences("habits_data", Context.MODE_PRIVATE)
            val gson = Gson()
            val json = gson.toJson(habitsList)
            sharedPrefs.edit().putString("habits_list", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
            // Handle the case where fragment might not be attached
            if (isAdded) {
                Toast.makeText(requireContext(), "Error saving habits: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadHabits() {
        try {
            val sharedPrefs = requireActivity().getSharedPreferences("habits_data", Context.MODE_PRIVATE)
            val gson = Gson()
            val json = sharedPrefs.getString("habits_list", null)
            
            if (json != null) {
                val type = object : TypeToken<List<Habit>>() {}.type
                habitsList.clear()
                habitsList.addAll(gson.fromJson(json, type))
                
                // Use post() to ensure RecyclerView is not in layout/scrolling state
                habitsRecyclerView.post {
                    try {
                        habitAdapter.notifyDataSetChanged()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        // Silently handle adapter update errors
                    }
                }
            }
            
            updateEmptyState()
            updateHabitsCount()
        } catch (e: Exception) {
            e.printStackTrace()
            // Handle the case where fragment might not be attached
            if (isAdded) {
                Toast.makeText(requireContext(), "Error loading habits: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateEmptyState() {
        try {
            if (habitsList.isEmpty()) {
                emptyStateContainer.visibility = View.VISIBLE
                habitsRecyclerView.visibility = View.GONE
            } else {
                emptyStateContainer.visibility = View.GONE
                habitsRecyclerView.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Silently handle UI update errors
        }
    }

    private fun updateHabitsCount() {
        try {
            val count = habitsList.size
            habitsCount.text = "$count habit${if (count != 1) "s" else ""}"
        } catch (e: Exception) {
            e.printStackTrace()
            // Silently handle UI update errors
        }
    }
    
    // Method to safely refresh the entire adapter
    private fun refreshAdapter() {
        try {
            habitsRecyclerView.post {
                try {
                    habitAdapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    e.printStackTrace()
                    // If adapter refresh fails, try to recreate it
                    try {
                        setupRecyclerView()
                    } catch (e2: Exception) {
                        e2.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
