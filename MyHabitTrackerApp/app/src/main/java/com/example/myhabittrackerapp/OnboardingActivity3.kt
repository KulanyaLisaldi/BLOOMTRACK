package com.example.myhabittrackerapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class OnboardingActivity3 : AppCompatActivity() {

    private lateinit var questionText: TextView
    private lateinit var nextButton: Button
    
    // Option layouts
    private lateinit var optionNotifications: LinearLayout
    private lateinit var optionSocial: LinearLayout
    private lateinit var optionRewards: LinearLayout
    private lateinit var optionProgress: LinearLayout
    
    // Radio buttons
    private lateinit var radioNotifications: RadioButton
    private lateinit var radioSocial: RadioButton
    private lateinit var radioRewards: RadioButton
    private lateinit var radioProgress: RadioButton
    
    private var selectedOption: String = "App notifications"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding3)

        // Initialize views
        initializeViews()

        // Set click listeners
        setupClickListeners()
    }

    private fun initializeViews() {
        questionText = findViewById(R.id.question_text)
        nextButton = findViewById(R.id.next_button)
        
        // Option layouts
        optionNotifications = findViewById(R.id.option_notifications)
        optionSocial = findViewById(R.id.option_social)
        optionRewards = findViewById(R.id.option_rewards)
        optionProgress = findViewById(R.id.option_progress)
        
        // Radio buttons
        radioNotifications = findViewById(R.id.radio_notifications)
        radioSocial = findViewById(R.id.radio_social)
        radioRewards = findViewById(R.id.radio_rewards)
        radioProgress = findViewById(R.id.radio_progress)
    }

    private fun setupClickListeners() {
        // Option click listeners
        optionNotifications.setOnClickListener {
            selectOption("App notifications", radioNotifications)
        }
        
        optionSocial.setOnClickListener {
            selectOption("Social accountability", radioSocial)
        }
        
        optionRewards.setOnClickListener {
            selectOption("Personal rewards", radioRewards)
        }
        
        optionProgress.setOnClickListener {
            selectOption("Progress tracking", radioProgress)
        }
        
        // Radio button click listeners
        radioNotifications.setOnClickListener {
            selectOption("App notifications", radioNotifications)
        }
        
        radioSocial.setOnClickListener {
            selectOption("Social accountability", radioSocial)
        }
        
        radioRewards.setOnClickListener {
            selectOption("Personal rewards", radioRewards)
        }
        
        radioProgress.setOnClickListener {
            selectOption("Progress tracking", radioProgress)
        }
        
        // Next button
        nextButton.setOnClickListener {
            completeOnboarding()
        }
    }
    
    private fun selectOption(option: String, radioButton: RadioButton) {
        // Uncheck all radio buttons
        radioNotifications.isChecked = false
        radioSocial.isChecked = false
        radioRewards.isChecked = false
        radioProgress.isChecked = false
        
        // Check selected radio button
        radioButton.isChecked = true
        
        // Update selected option
        selectedOption = option
        
        // Save selection to SharedPreferences
        saveSelection(option)
    }
    
    private fun saveSelection(option: String) {
        val sharedPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        sharedPrefs.edit().putString("motivation_method", option).apply()
    }

    private fun completeOnboarding() {
        // Save the final selection
        saveSelection(selectedOption)
        
        // Mark onboarding as completed
        val sharedPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        sharedPrefs.edit().putBoolean("onboarding_completed", true).apply()
        
        Toast.makeText(this, "Onboarding completed! Moving to login", Toast.LENGTH_SHORT).show()
        
        // Navigate to LoginActivity
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()

        // Add smooth transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
