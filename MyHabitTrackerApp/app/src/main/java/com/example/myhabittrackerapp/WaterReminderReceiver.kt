package com.example.myhabittrackerapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

class WaterReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "MARK_DONE" -> {
                // User marked the reminder as done
                val waterReminderManager = WaterReminderManager(context)
                waterReminderManager.dismissNotification()
                Toast.makeText(context, "💧 Great job staying hydrated!", Toast.LENGTH_SHORT).show()
            }
            else -> {
                // Show water reminder notification
                val waterReminderManager = WaterReminderManager(context)
                waterReminderManager.showWaterReminderNotification()
                
                // Reschedule the next alarm
                val sharedPrefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
                val isHydrationEnabled = sharedPrefs.getBoolean("hydration_reminder", false)
                val reminderTime = sharedPrefs.getString("reminder_time", "30 Min") ?: "30 Min"
                
                if (isHydrationEnabled) {
                    val intervalMinutes = parseReminderTime(reminderTime)
                    waterReminderManager.startWaterReminder(intervalMinutes)
                }
            }
        }
    }

    private fun parseReminderTime(timeString: String): Int {
        return when (timeString) {
            "1 Min" -> 1
            "15 Min" -> 15
            "30 Min" -> 30
            "45 Min" -> 45
            "1 Hour" -> 60
            "2 Hours" -> 120
            else -> 30 // Default to 30 minutes
        }
    }
}
