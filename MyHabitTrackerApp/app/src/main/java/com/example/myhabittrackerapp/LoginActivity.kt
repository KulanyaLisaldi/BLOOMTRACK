package com.example.myhabittrackerapp

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var rememberMeCheckBox: CheckBox
    private lateinit var loginButton: Button
    private lateinit var signUpText: TextView
    private lateinit var forgotPasswordText: TextView
    private lateinit var googleButton: LinearLayout
    private lateinit var facebookButton: LinearLayout
    private lateinit var passwordToggle: ImageView

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize views
        initializeViews()

        // Setup click listeners
        setupClickListeners()

        // Load saved credentials if remember me was checked
        loadSavedCredentials()
    }

    private fun initializeViews() {
        emailEditText = findViewById(R.id.email_edit_text)
        passwordEditText = findViewById(R.id.password_edit_text)
        rememberMeCheckBox = findViewById(R.id.remember_me_checkbox)
        loginButton = findViewById(R.id.login_button)
        signUpText = findViewById(R.id.sign_up_text)
        forgotPasswordText = findViewById(R.id.forgot_password_text)
        googleButton = findViewById(R.id.google_button)  // Now LinearLayout
        facebookButton = findViewById(R.id.facebook_button)  // Now LinearLayout
        passwordToggle = findViewById(R.id.password_toggle)
    }

    private fun setupClickListeners() {
        loginButton.setOnClickListener {
            performLogin()
        }

        signUpText.setOnClickListener {
            navigateToSignUp()
        }

        forgotPasswordText.setOnClickListener {
            handleForgotPassword()
        }

        googleButton.setOnClickListener {
            handleGoogleLogin()
        }

        facebookButton.setOnClickListener {
            handleFacebookLogin()
        }

        passwordToggle.setOnClickListener {
            togglePasswordVisibility()
        }
    }

    private fun performLogin() {
        try {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString()

            // Validate input
            if (!validateInput(email, password)) {
                return
            }

        // Check credentials (in real app, this would be server validation)
        if (isValidCredentials(email, password)) {
            // Save credentials if remember me is checked
            if (rememberMeCheckBox.isChecked) {
                saveCredentials(email, password)
            } else {
                clearSavedCredentials()
            }

            // Mark user as logged in
            val sharedPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
            sharedPrefs.edit().apply {
                putBoolean("user_logged_in", true)
                putString("user_email", email)
                apply()
            }

            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()

            // Navigate to MainActivity
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
        }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Login error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            emailEditText.error = "Email is required"
            emailEditText.requestFocus()
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.error = "Please enter a valid email"
            emailEditText.requestFocus()
            return false
        }

        if (password.isEmpty()) {
            passwordEditText.error = "Password is required"
            passwordEditText.requestFocus()
            return false
        }

        if (password.length < 6) {
            passwordEditText.error = "Password must be at least 6 characters"
            passwordEditText.requestFocus()
            return false
        }

        return true
    }

    private fun isValidCredentials(email: String, password: String): Boolean {
        // For demo purposes, accept any valid email with password "123456"
        // In real app, validate against server/database
        val sharedPrefs = getSharedPreferences("user_accounts", MODE_PRIVATE)
        val savedPassword = sharedPrefs.getString("user_$email", null)

        // If user doesn't exist, check default demo account
        if (savedPassword == null) {
            return email == "demo@dailydo.com" && password == "123456"
        }

        return savedPassword == password
    }

    private fun saveCredentials(email: String, password: String) {
        val sharedPrefs = getSharedPreferences("login_credentials", MODE_PRIVATE)
        sharedPrefs.edit().apply {
            putString("saved_email", email)
            putString("saved_password", password)
            putBoolean("remember_me", true)
            apply()
        }
    }

    private fun clearSavedCredentials() {
        val sharedPrefs = getSharedPreferences("login_credentials", MODE_PRIVATE)
        sharedPrefs.edit().clear().apply()
    }

    private fun loadSavedCredentials() {
        val sharedPrefs = getSharedPreferences("login_credentials", MODE_PRIVATE)
        val rememberMe = sharedPrefs.getBoolean("remember_me", false)

        if (rememberMe) {
            val savedEmail = sharedPrefs.getString("saved_email", "")
            val savedPassword = sharedPrefs.getString("saved_password", "")

            emailEditText.setText(savedEmail)
            passwordEditText.setText(savedPassword)
            rememberMeCheckBox.isChecked = true
        }
    }

    private fun togglePasswordVisibility() {
        if (isPasswordVisible) {
            // Hide password
            passwordEditText.transformationMethod = PasswordTransformationMethod.getInstance()
            passwordToggle.setImageResource(R.drawable.ic_eye_off)
            isPasswordVisible = false
        } else {
            // Show password
            passwordEditText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            passwordToggle.setImageResource(R.drawable.ic_eye)
            isPasswordVisible = true
        }

        // Move cursor to end
        passwordEditText.setSelection(passwordEditText.text.length)
    }

    private fun navigateToSignUp() {
        Toast.makeText(this, "Navigating to Sign Up", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, SignUpActivity::class.java)
        startActivity(intent)
        // Remove the animation calls if you don't have those animations
        // overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    private fun handleForgotPassword() {
        // Create forgot password dialog
        val builder = android.app.AlertDialog.Builder(this)
        val input = EditText(this)
        input.hint = "Enter your email address"
        input.inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS

        builder.setTitle("Reset Password")
            .setMessage("Enter your email address to receive password reset instructions")
            .setView(input)
            .setPositiveButton("Send") { _, _ ->
                val email = input.text.toString().trim()
                if (email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(this, "Password reset instructions sent to $email", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleGoogleLogin() {
        Toast.makeText(this, "Google login functionality would be implemented here", Toast.LENGTH_SHORT).show()
        // TODO: Implement Google Sign-In SDK integration
    }

    private fun handleFacebookLogin() {
        Toast.makeText(this, "Facebook login functionality would be implemented here", Toast.LENGTH_SHORT).show()
        // TODO: Implement Facebook Login SDK integration
    }

    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }
}