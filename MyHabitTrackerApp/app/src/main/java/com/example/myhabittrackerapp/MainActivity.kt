package com.example.myhabittrackerapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView

    private val homeFragment = HomeFragment()
    private val habitFragment = HabitFragment()
    private val moodFragment = MoodFragment()
    private val settingsFragment = SettingsFragment()
    private var activeFragment: Fragment = homeFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        try {
            // Initialize views
            initializeViews()

            // Setup fragments
            setupFragments()

            // Setup bottom navigation
            setupBottomNavigation()
        } catch (e: Exception) {
            e.printStackTrace()
            // If there's an error, show a simple error message
            Toast.makeText(this, "App initialization error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initializeViews() {
        bottomNavigation = findViewById(R.id.bottom_navigation)
    }

    private fun setupFragments() {
        try {
            // Add all fragments to the container
            supportFragmentManager.beginTransaction().apply {
                add(R.id.fragment_container, homeFragment, "HOME")
                add(R.id.fragment_container, habitFragment, "HABITS")
                add(R.id.fragment_container, moodFragment, "MOOD")
                add(R.id.fragment_container, settingsFragment, "SETTINGS")

                // Hide all fragments except home
                hide(habitFragment)
                hide(moodFragment)
                hide(settingsFragment)

                commit()
            }
            
            // Fragments initialized successfully
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Fragment setup error: ${e.message}", Toast.LENGTH_LONG).show()
            // If there's an error, just show home fragment
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, homeFragment, "HOME")
                .commit()
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    showFragment(homeFragment)
                    true
                }
                R.id.nav_habits -> {
                    showFragment(habitFragment)
                    true
                }
                R.id.nav_mood -> {
                    showFragment(moodFragment)
                    true
                }
                R.id.nav_settings -> {
                    showFragment(settingsFragment)
                    true
                }
                else -> false
            }
        }

        // Set home as default selected
        bottomNavigation.selectedItemId = R.id.nav_home
    }

    private fun showFragment(fragment: Fragment) {
        try {
            // Check if fragment is already active to avoid unnecessary operations
            if (activeFragment == fragment) {
                // Fragment is already active, just refresh if it's home
                if (fragment == homeFragment && fragment.isAdded) {
                    homeFragment.refreshProgress()
                }
                return
            }
            
            // Check if fragment is added
            if (!fragment.isAdded) {
                supportFragmentManager.beginTransaction()
                    .add(R.id.fragment_container, fragment)
                    .commit()
                // Wait for fragment to be attached
                return
            }
            
            supportFragmentManager.beginTransaction().apply {
                hide(activeFragment)
                show(fragment)
                activeFragment = fragment
                commit()
            }
            
            // Refresh home progress when switching back to home (only if attached)
            if (fragment == homeFragment && fragment.isAdded) {
                homeFragment.refreshProgress()
            }
            
            // Fragment switched successfully
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error showing fragment: ${e.message}", Toast.LENGTH_LONG).show()
            // If there's an error, just show home fragment
            try {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, homeFragment)
                    .commit()
                activeFragment = homeFragment
            } catch (e2: Exception) {
                e2.printStackTrace()
            }
        }
    }

    override fun onBackPressed() {
        // If not on home fragment, go to home
        if (activeFragment != homeFragment) {
            bottomNavigation.selectedItemId = R.id.nav_home
            showFragment(homeFragment)
        } else {
            super.onBackPressed()
        }
    }
}