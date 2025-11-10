package com.example.myhabittrackerapp

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class WaterReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            // Show the water reminder notification
            val waterReminderManager = WaterReminderManager(applicationContext)
            waterReminderManager.showWaterReminderNotification()
            
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
