package com.example.myhabittrackerapp

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var dateText: TextView
    private lateinit var welcomeText: TextView
    private lateinit var progressCircle: ProgressBar
    private lateinit var progressPercentage: TextView
    private lateinit var progressDescription: TextView
    private lateinit var hydrationToggle: Switch
    private lateinit var reminderTimeSpinner: Spinner

    private val reminderTimes = arrayOf("1 Min", "15 Min", "30 Min", "45 Min", "1 Hour", "2 Hours")
    
    // Habit data for progress calculation
    private var habitsList = mutableListOf<Habit>()
    
    // Water reminder manager
    private lateinit var waterReminderManager: WaterReminderManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initializeViews(view)
        initializeWaterReminderManager()
        setupViews()
        setupClickListeners()
        setupHydrationReminder()
    }

    private fun initializeViews(view: View) {
        dateText = view.findViewById(R.id.date_text)
        welcomeText = view.findViewById(R.id.welcome_text)
        progressCircle = view.findViewById(R.id.progress_circle)
        progressPercentage = view.findViewById(R.id.progress_percentage)
        progressDescription = view.findViewById(R.id.progress_description)
        hydrationToggle = view.findViewById(R.id.hydration_toggle)
        reminderTimeSpinner = view.findViewById(R.id.reminder_time_spinner)
    }

    private fun initializeWaterReminderManager() {
        try {
            waterReminderManager = WaterReminderManager(requireContext())
        } catch (e: Exception) {
            e.printStackTrace()
            // Handle initialization error gracefully
        }
    }

    private fun setupViews() {
        // Set current date
        val currentDate = SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault()).format(Date())
        dateText.text = currentDate

        // Set welcome message
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        val userName = sharedPrefs.getString("user_name", "User") ?: "User"
        welcomeText.text = "Hello, $userName !"

        // Setup hydration reminder
        setupHydrationReminder()

        // Load habits and update progress
        loadHabitsAndUpdateProgress()
    }

    private fun setupClickListeners() {
        // Setup reminder time spinner
        val reminderAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, reminderTimes)
        reminderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        reminderTimeSpinner.adapter = reminderAdapter

        // Set current reminder time
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        val currentReminderTime = sharedPrefs.getString("reminder_time", "1 Min") ?: "1 Min"
        val reminderIndex = reminderTimes.indexOf(currentReminderTime)
        if (reminderIndex >= 0) {
            reminderTimeSpinner.setSelection(reminderIndex)
        }

        reminderTimeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedTime = reminderTimes[position]
                saveReminderTime(selectedTime)
                
                // Restart reminder if it's currently enabled
                val isHydrationEnabled = sharedPrefs.getBoolean("hydration_reminder", false)
                if (isHydrationEnabled) {
                    val intervalMinutes = parseReminderTime(selectedTime)
                    waterReminderManager.startWaterReminder(intervalMinutes)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Setup hydration toggle
        hydrationToggle.setOnCheckedChangeListener { _, isChecked ->
            try {
                saveHydrationSetting(isChecked)
                if (isChecked) {
                    requestNotificationPermission()
                    val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                    val reminderTime = sharedPrefs.getString("reminder_time", "1 Min") ?: "1 Min"
                    val intervalMinutes = parseReminderTime(reminderTime)
                    waterReminderManager.startWaterReminder(intervalMinutes)
                    Toast.makeText(requireContext(), "Water reminder started! ($reminderTime intervals)", Toast.LENGTH_SHORT).show()
                } else {
                    waterReminderManager.cancelWaterReminder()
                    Toast.makeText(requireContext(), "Water reminder stopped", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (isAdded) {
                    Toast.makeText(requireContext(), "Error with water reminder: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupHydrationReminder() {
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        val isHydrationEnabled = sharedPrefs.getBoolean("hydration_reminder", false)
        val reminderTime = sharedPrefs.getString("reminder_time", "1 Min") ?: "1 Min"

        hydrationToggle.isChecked = isHydrationEnabled

        // Set spinner selection
        val reminderIndex = reminderTimes.indexOf(reminderTime)
        if (reminderIndex >= 0) {
            reminderTimeSpinner.setSelection(reminderIndex)
        }
    }

    private fun saveHydrationSetting(enabled: Boolean) {
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("hydration_reminder", enabled).apply()
    }

    private fun saveReminderTime(time: String) {
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().putString("reminder_time", time).apply()
    }

    private fun parseReminderTime(timeString: String): Int {
        return when (timeString) {
            "1 Min" -> 1
            "15 Min" -> 15
            "30 Min" -> 30
            "45 Min" -> 45
            "1 Hour" -> 60
            "2 Hours" -> 120
            else -> 1 // Default to 1 minute for testing
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS
            if (ActivityCompat.checkSelfPermission(requireContext(), permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(), arrayOf(permission), 1001)
            }
        }
    }

    // Method to test notification immediately (can be called from MainActivity)
    fun testWaterReminder() {
        try {
            waterReminderManager.showWaterReminderNotification()
            Toast.makeText(requireContext(), "Test notification sent!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            if (isAdded) {
                Toast.makeText(requireContext(), "Error testing water reminder: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun loadHabitsAndUpdateProgress() {
        // Check if fragment is added before accessing activity
        if (!isAdded) {
            return
        }
        
        try {
            val sharedPrefs = requireActivity().getSharedPreferences("habits_data", Context.MODE_PRIVATE)
            val gson = Gson()
            val json = sharedPrefs.getString("habits_list", null)
            
            if (json != null) {
                val type = object : TypeToken<List<Habit>>() {}.type
                habitsList.clear()
                habitsList.addAll(gson.fromJson(json, type))
            }
            
            updateProgress()
        } catch (e: Exception) {
            e.printStackTrace()
            // Fragment might not be attached, ignore the error
        }
    }

    private fun updateProgress() {
        if (habitsList.isEmpty()) {
            // No habits - show 0% progress
            progressCircle.progress = 0
            progressPercentage.text = "0%"
            progressDescription.text = "No habits yet!\nCreate your first habit to get started."
        } else {
            val completedHabits = habitsList.count { it.isCompleted }
            val totalHabits = habitsList.size
            val progressPercentageValue = if (totalHabits > 0) {
                (completedHabits * 100) / totalHabits
            } else 0
            
            progressCircle.progress = progressPercentageValue
            progressPercentage.text = "$progressPercentageValue%"
            
            if (completedHabits == totalHabits && totalHabits > 0) {
                progressDescription.text = "All habits completed!\nGreat job today! 🎉"
            } else {
                progressDescription.text = "$completedHabits of $totalHabits habits\ncompleted today!"
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Update progress when returning to home screen
        // Only update if fragment is added
        if (isAdded) {
            loadHabitsAndUpdateProgress()
        }
    }
    
    fun refreshProgress() {
        // Public method to refresh progress from MainActivity
        // Only refresh if fragment is added
        if (isAdded) {
            loadHabitsAndUpdateProgress()
        }
    }
}