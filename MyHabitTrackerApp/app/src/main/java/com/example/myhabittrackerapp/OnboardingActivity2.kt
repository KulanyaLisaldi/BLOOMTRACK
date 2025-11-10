package com.example.myhabittrackerapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class OnboardingActivity2 : AppCompatActivity() {

    private lateinit var questionText: TextView
    private lateinit var nextButton: Button
    
    // Option layouts
    private lateinit var optionConsistent: LinearLayout
    private lateinit var optionImproving: LinearLayout
    private lateinit var optionCycles: LinearLayout
    private lateinit var optionStarting: LinearLayout
    
    // Radio buttons
    private lateinit var radioConsistent: RadioButton
    private lateinit var radioImproving: RadioButton
    private lateinit var radioCycles: RadioButton
    private lateinit var radioStarting: RadioButton
    
    private var selectedOption: String = "Very consistent person"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding2)

        // Initialize views
        initializeViews()

        // Set click listeners
        setupClickListeners()
    }

    private fun initializeViews() {
        questionText = findViewById(R.id.question_text)
        nextButton = findViewById(R.id.next_button)
        
        // Option layouts
        optionConsistent = findViewById(R.id.option_consistent)
        optionImproving = findViewById(R.id.option_improving)
        optionCycles = findViewById(R.id.option_cycles)
        optionStarting = findViewById(R.id.option_starting)
        
        // Radio buttons
        radioConsistent = findViewById(R.id.radio_consistent)
        radioImproving = findViewById(R.id.radio_improving)
        radioCycles = findViewById(R.id.radio_cycles)
        radioStarting = findViewById(R.id.radio_starting)
    }

    private fun setupClickListeners() {
        // Option click listeners
        optionConsistent.setOnClickListener {
            selectOption("Very consistent person", radioConsistent)
        }
        
        optionImproving.setOnClickListener {
            selectOption("Improving steadily", radioImproving)
        }
        
        optionCycles.setOnClickListener {
            selectOption("Up and down cycles", radioCycles)
        }
        
        optionStarting.setOnClickListener {
            selectOption("Just getting started", radioStarting)
        }
        
        // Radio button click listeners
        radioConsistent.setOnClickListener {
            selectOption("Very consistent person", radioConsistent)
        }
        
        radioImproving.setOnClickListener {
            selectOption("Improving steadily", radioImproving)
        }
        
        radioCycles.setOnClickListener {
            selectOption("Up and down cycles", radioCycles)
        }
        
        radioStarting.setOnClickListener {
            selectOption("Just getting started", radioStarting)
        }
        
        // Next button
        nextButton.setOnClickListener {
            navigateToNextOnboarding()
        }
    }
    
    private fun selectOption(option: String, radioButton: RadioButton) {
        // Uncheck all radio buttons
        radioConsistent.isChecked = false
        radioImproving.isChecked = false
        radioCycles.isChecked = false
        radioStarting.isChecked = false
        
        // Check selected radio button
        radioButton.isChecked = true
        
        // Update selected option
        selectedOption = option
        
        // Save selection to SharedPreferences
        saveSelection(option)
    }
    
    private fun saveSelection(option: String) {
        val sharedPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        sharedPrefs.edit().putString("consistency_level", option).apply()
    }

    private fun navigateToNextOnboarding() {
        // Save the selection before navigating
        saveSelection(selectedOption)
        
        Toast.makeText(this, "Moving to next screen", Toast.LENGTH_SHORT).show()
        
        val intent = Intent(this, OnboardingActivity3::class.java)
        startActivity(intent)

        // Add smooth transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}
