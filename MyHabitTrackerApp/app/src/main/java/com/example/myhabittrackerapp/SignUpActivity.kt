package com.example.myhabittrackerapp

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class SignUpActivity : AppCompatActivity() {

    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var termsCheckbox: CheckBox
    private lateinit var termsLink: TextView
    private lateinit var signUpButton: Button
    private lateinit var logInText: TextView
    private lateinit var googleButton: LinearLayout
    private lateinit var facebookButton: LinearLayout
    private lateinit var passwordToggle: ImageView
    private lateinit var confirmPasswordToggle: ImageView

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        // Initialize views
        initializeViews()

        // Setup click listeners
        setupClickListeners()
    }

    private fun initializeViews() {
        nameEditText = findViewById(R.id.name_edit_text)
        emailEditText = findViewById(R.id.email_edit_text)
        passwordEditText = findViewById(R.id.password_edit_text)
        confirmPasswordEditText = findViewById(R.id.confirm_password_edit_text)
        termsCheckbox = findViewById(R.id.terms_checkbox)
        termsLink = findViewById(R.id.terms_link)
        signUpButton = findViewById(R.id.sign_up_button)
        logInText = findViewById(R.id.log_in_text)
        googleButton = findViewById(R.id.google_button)      // Now LinearLayout
        facebookButton = findViewById(R.id.facebook_button)  // Now LinearLayout
        passwordToggle = findViewById(R.id.password_toggle)
        confirmPasswordToggle = findViewById(R.id.confirm_password_toggle)
    }

    private fun setupClickListeners() {
        signUpButton.setOnClickListener {
            performSignUp()
        }

        logInText.setOnClickListener {
            navigateToLogin()
        }

        googleButton.setOnClickListener {
            handleGoogleSignUp()
        }

        facebookButton.setOnClickListener {
            handleFacebookSignUp()
        }

        passwordToggle.setOnClickListener {
            togglePasswordVisibility()
        }

        confirmPasswordToggle.setOnClickListener {
            toggleConfirmPasswordVisibility()
        }

        termsLink.setOnClickListener {
            showTermsAndConditions()
        }
    }

    private fun performSignUp() {
        val name = nameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString()
        val confirmPassword = confirmPasswordEditText.text.toString()

        // Validate input
        if (!validateInput(name, email, password, confirmPassword)) {
            return
        }

        // Check if terms are accepted
        if (!termsCheckbox.isChecked) {
            Toast.makeText(this, "Please accept the Terms & Conditions", Toast.LENGTH_SHORT).show()
            return
        }

        // Check if user already exists
        if (isUserExists(email)) {
            Toast.makeText(this, "User with this email already exists", Toast.LENGTH_SHORT).show()
            return
        }

        // Save user account
        saveUserAccount(name, email, password)

        // Mark user as logged in
        val sharedPrefs = getSharedPreferences("app_preferences", MODE_PRIVATE)
        sharedPrefs.edit().apply {
            putBoolean("user_logged_in", true)
            putString("user_email", email)
            putString("user_name", name)
            apply()
        }

        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()

        // Navigate to LoginActivity instead of MainActivity
        navigateToLogin()
    }

    private fun validateInput(name: String, email: String, password: String, confirmPassword: String): Boolean {
        if (name.isEmpty()) {
            nameEditText.error = "Name is required"
            nameEditText.requestFocus()
            return false
        }

        if (name.length < 2) {
            nameEditText.error = "Name must be at least 2 characters"
            nameEditText.requestFocus()
            return false
        }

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

        if (confirmPassword.isEmpty()) {
            confirmPasswordEditText.error = "Password confirmation is required"
            confirmPasswordEditText.requestFocus()
            return false
        }

        if (password != confirmPassword) {
            confirmPasswordEditText.error = "Passwords do not match"
            confirmPasswordEditText.requestFocus()
            return false
        }

        return true
    }

    private fun isUserExists(email: String): Boolean {
        val sharedPrefs = getSharedPreferences("user_accounts", MODE_PRIVATE)
        return sharedPrefs.contains("user_$email")
    }

    private fun saveUserAccount(name: String, email: String, password: String) {
        val sharedPrefs = getSharedPreferences("user_accounts", MODE_PRIVATE)
        sharedPrefs.edit().apply {
            putString("user_$email", password)
            putString("name_$email", name)
            apply()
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

    private fun toggleConfirmPasswordVisibility() {
        if (isConfirmPasswordVisible) {
            // Hide password
            confirmPasswordEditText.transformationMethod = PasswordTransformationMethod.getInstance()
            confirmPasswordToggle.setImageResource(R.drawable.ic_eye_off)
            isConfirmPasswordVisible = false
        } else {
            // Show password
            confirmPasswordEditText.transformationMethod = HideReturnsTransformationMethod.getInstance()
            confirmPasswordToggle.setImageResource(R.drawable.ic_eye)
            isConfirmPasswordVisible = true
        }

        // Move cursor to end
        confirmPasswordEditText.setSelection(confirmPasswordEditText.text.length)
    }

    private fun navigateToLogin() {
        Toast.makeText(this, "Navigating to Log In", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish() // Close signup activity
        // Remove the animation calls if you don't have those animations
        // overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }

    private fun showTermsAndConditions() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Terms & Conditions")
            .setMessage("By creating an account, you agree to our Terms of Service and Privacy Policy. This includes:\n\n• Data collection and storage\n• Usage analytics\n• Email communications\n• Account security\n\nFor full details, visit our website.")
            .setPositiveButton("Accept") { _, _ ->
                termsCheckbox.isChecked = true
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun handleGoogleSignUp() {
        Toast.makeText(this, "Google sign up functionality would be implemented here", Toast.LENGTH_SHORT).show()
        // TODO: Implement Google Sign-In SDK integration
    }

    private fun handleFacebookSignUp() {
        Toast.makeText(this, "Facebook sign up functionality would be implemented here", Toast.LENGTH_SHORT).show()
        // TODO: Implement Facebook Login SDK integration
    }

    override fun onBackPressed() {
        super.onBackPressed()
        navigateToLogin()
    }
}