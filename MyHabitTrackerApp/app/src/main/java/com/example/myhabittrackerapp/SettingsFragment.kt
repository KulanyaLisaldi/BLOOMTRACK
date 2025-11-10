package com.example.myhabittrackerapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {

    private lateinit var userNameText: TextView
    private lateinit var userEmailText: TextView
    private lateinit var aboutLayout: LinearLayout
    private lateinit var notificationsToggle: Switch
    private lateinit var darkModeToggle: Switch
    private lateinit var logoutButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            initializeViews(view)
            setupUserInfo()
            setupClickListeners()
            loadSettings()
        } catch (e: Exception) {
            e.printStackTrace()
            if (isAdded) {
                Toast.makeText(requireContext(), "SettingsFragment error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun initializeViews(view: View) {
        userNameText = view.findViewById(R.id.user_name_text)
        userEmailText = view.findViewById(R.id.user_email_text)
        aboutLayout = view.findViewById(R.id.about_layout)
        notificationsToggle = view.findViewById(R.id.notifications_toggle)
        darkModeToggle = view.findViewById(R.id.dark_mode_toggle)
        logoutButton = view.findViewById(R.id.logout_button)
    }

    private fun setupUserInfo() {
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        val userName = sharedPrefs.getString("user_name", "User") ?: "User"
        val userEmail = sharedPrefs.getString("user_email", "user@example.com") ?: "user@example.com"

        userNameText.text = userName
        userEmailText.text = userEmail
    }

    private fun setupClickListeners() {
        aboutLayout.setOnClickListener {
            showAboutDialog()
        }

        notificationsToggle.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationSetting(isChecked)
            Toast.makeText(requireContext(),
                if (isChecked) "Notifications enabled" else "Notifications disabled",
                Toast.LENGTH_SHORT).show()
        }

        darkModeToggle.setOnCheckedChangeListener { _, isChecked ->
            saveDarkModeSetting(isChecked)
            Toast.makeText(requireContext(),
                if (isChecked) "Dark mode enabled (restart app)" else "Light mode enabled",
                Toast.LENGTH_SHORT).show()
        }

        logoutButton.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("About BLOOM TRACK")
            .setMessage("BLOOM TRACK - Habit Tracker\n\nVersion: 1.0.0\n\nA simple and beautiful habit tracking app to help you build better habits and track your mood daily.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        // Clear user session
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().apply {
            putBoolean("user_logged_in", false)
            remove("user_email")
            remove("user_name")
            apply()
        }

        Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()

        // Navigate to login
        val intent = Intent(requireActivity(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().finish()
    }

    private fun saveNotificationSetting(enabled: Boolean) {
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("notifications_enabled", enabled).apply()
    }

    private fun saveDarkModeSetting(enabled: Boolean) {
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("dark_mode_enabled", enabled).apply()
    }

    private fun loadSettings() {
        val sharedPrefs = requireActivity().getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
        notificationsToggle.isChecked = sharedPrefs.getBoolean("notifications_enabled", true)
        darkModeToggle.isChecked = sharedPrefs.getBoolean("dark_mode_enabled", false)
    }
}
