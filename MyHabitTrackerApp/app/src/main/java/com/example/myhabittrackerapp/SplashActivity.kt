package com.example.myhabittrackerapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    private lateinit var logoCircle: ImageView
    private lateinit var appName: TextView
    private lateinit var tagline: TextView

    companion object {
        private const val SPLASH_DURATION = 2000L // 2 seconds
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Initialize views
        logoCircle = findViewById(R.id.logo_circle)
        appName = findViewById(R.id.app_name)
        tagline = findViewById(R.id.tagline)

        // Start animations
        startAnimations()

        // Navigate to onboarding or main activity after delay
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToNextScreen()
        }, SPLASH_DURATION)
    }

    private fun startAnimations() {
        // Show logo immediately with animation
        logoCircle.visibility = View.VISIBLE
        val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
        logoCircle.startAnimation(scaleUp)

        // Show app name after 500ms
        Handler(Looper.getMainLooper()).postDelayed({
            appName.visibility = View.VISIBLE
            val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
            appName.startAnimation(fadeIn)
        }, 500)

        // Show tagline after 1000ms
        Handler(Looper.getMainLooper()).postDelayed({
            tagline.visibility = View.VISIBLE
            val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
            tagline.startAnimation(slideUp)
        }, 1000)
    }

    private fun navigateToNextScreen() {
        // Check if user has completed onboarding
        val sharedPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        val isOnboardingCompleted = sharedPrefs.getBoolean("onboarding_completed", false)
        val isUserLoggedIn = sharedPrefs.getBoolean("user_logged_in", false)

        val intent = when {
            !isUserLoggedIn -> {
                // Navigate to login/signup
                Intent(this, OnboardingActivity1::class.java)
            }
            else -> {
                // Navigate to main activity
                Intent(this, OnboardingActivity1::class.java)
            }
        }

        startActivity(intent)
        finish() // Close splash activity
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

//    @Deprecated("Deprecated in Java")
//    override fun onBackPressed() {
//        // Disable back button on splash screen
//        // Do nothing
//    }
}