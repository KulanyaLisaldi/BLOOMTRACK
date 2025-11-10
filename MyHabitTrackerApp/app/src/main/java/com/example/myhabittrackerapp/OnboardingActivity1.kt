package com.example.myhabittrackerapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class OnboardingActivity1 : AppCompatActivity() {

    private lateinit var questionText: TextView
    private lateinit var nextButton: Button
    
    // Option layouts
    private lateinit var optionSleep: LinearLayout
    private lateinit var optionHealth: LinearLayout
    private lateinit var optionWork: LinearLayout
    private lateinit var optionMental: LinearLayout
    
    // Radio buttons
    private lateinit var radioSleep: RadioButton
    private lateinit var radioHealth: RadioButton
    private lateinit var radioWork: RadioButton
    private lateinit var radioMental: RadioButton
    
    private var selectedOption: String = "Sleep & Rest"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding1)

        // Initialize views
        initializeViews()

        // Set click listeners
        setupClickListeners()
    }

    private fun initializeViews() {
        questionText = findViewById(R.id.question_text)
        nextButton = findViewById(R.id.next_button)
        
        // Option layouts
        optionSleep = findViewById(R.id.option_sleep)
        optionHealth = findViewById(R.id.option_health)
        optionWork = findViewById(R.id.option_work)
        optionMental = findViewById(R.id.option_mental)
        
        // Radio buttons
        radioSleep = findViewById(R.id.radio_sleep)
        radioHealth = findViewById(R.id.radio_health)
        radioWork = findViewById(R.id.radio_work)
        radioMental = findViewById(R.id.radio_mental)
    }

    private fun setupClickListeners() {
        // Option click listeners
        optionSleep.setOnClickListener {
            selectOption("Sleep & Rest", radioSleep)
        }
        
        optionHealth.setOnClickListener {
            selectOption("Health & Nutrition", radioHealth)
        }
        
        optionWork.setOnClickListener {
            selectOption("Work & Productivity", radioWork)
        }
        
        optionMental.setOnClickListener {
            selectOption("Mental Wellbeing", radioMental)
        }
        
        // Radio button click listeners
        radioSleep.setOnClickListener {
            selectOption("Sleep & Rest", radioSleep)
        }
        
        radioHealth.setOnClickListener {
            selectOption("Health & Nutrition", radioHealth)
        }
        
        radioWork.setOnClickListener {
            selectOption("Work & Productivity", radioWork)
        }
        
        radioMental.setOnClickListener {
            selectOption("Mental Wellbeing", radioMental)
        }
        
        // Next button
        nextButton.setOnClickListener {
            navigateToNextOnboarding()
        }
    }
    
    private fun selectOption(option: String, radioButton: RadioButton) {
        // Uncheck all radio buttons
        radioSleep.isChecked = false
        radioHealth.isChecked = false
        radioWork.isChecked = false
        radioMental.isChecked = false
        
        // Check selected radio button
        radioButton.isChecked = true
        
        // Update selected option
        selectedOption = option
        
        // Save selection to SharedPreferences
        saveSelection(option)
    }
    
    private fun saveSelection(option: String) {
        val sharedPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        sharedPrefs.edit().putString("improvement_area", option).apply()
    }

    private fun navigateToNextOnboarding() {
        // Save the selection before navigating
        saveSelection(selectedOption)
        
        Toast.makeText(this, "Moving to next screen", Toast.LENGTH_SHORT).show()
        
        val intent = Intent(this, OnboardingActivity2::class.java)
        startActivity(intent)

        // Add smooth transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
