package com.example.myhabittrackerapp

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Test activity to verify water reminder functionality
 * This can be used to test the 1-minute reminder interval
 */
class WaterReminderTestActivity : AppCompatActivity() {

    private lateinit var waterReminderManager: WaterReminderManager
    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var testNotificationButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Create a simple test layout programmatically
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 50, 50, 50)
        }

        statusText = TextView(this).apply {
            text = "Water Reminder Test"
            textSize = 18f
            setPadding(0, 0, 0, 30)
        }

        startButton = Button(this).apply {
            text = "Start 1-Minute Reminder"
            setOnClickListener { startReminder() }
        }

        stopButton = Button(this).apply {
            text = "Stop Reminder"
            setOnClickListener { stopReminder() }
        }

        testNotificationButton = Button(this).apply {
            text = "Test Notification Now"
            setOnClickListener { testNotification() }
        }

        layout.addView(statusText)
        layout.addView(startButton)
        layout.addView(stopButton)
        layout.addView(testNotificationButton)

        setContentView(layout)

        waterReminderManager = WaterReminderManager(this)
        updateStatus()
    }

    private fun startReminder() {
        // Save settings
        val sharedPrefs = getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit()
            .putBoolean("hydration_reminder", true)
            .putString("reminder_time", "1 Min")
            .apply()

        // Start the reminder
        waterReminderManager.startWaterReminder(1) // 1 minute interval
        updateStatus()
        Toast.makeText(this, "💧 1-minute water reminder started!", Toast.LENGTH_SHORT).show()
    }

    private fun stopReminder() {
        // Save settings
        val sharedPrefs = getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit()
            .putBoolean("hydration_reminder", false)
            .apply()

        // Stop the reminder
        waterReminderManager.cancelWaterReminder()
        updateStatus()
        Toast.makeText(this, "💧 Water reminder stopped!", Toast.LENGTH_SHORT).show()
    }

    private fun testNotification() {
        waterReminderManager.showWaterReminderNotification()
        Toast.makeText(this, "💧 Test notification sent!", Toast.LENGTH_SHORT).show()
    }

    private fun updateStatus() {
        val sharedPrefs = getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        val isEnabled = sharedPrefs.getBoolean("hydration_reminder", false)
        val reminderTime = sharedPrefs.getString("reminder_time", "1 Min") ?: "1 Min"
        
        statusText.text = "Status: ${if (isEnabled) "ENABLED" else "DISABLED"}\n" +
                "Interval: $reminderTime\n" +
                "Last updated: ${java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())}"
    }
}
