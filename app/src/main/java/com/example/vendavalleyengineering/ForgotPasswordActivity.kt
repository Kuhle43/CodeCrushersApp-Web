package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var emailEditText: EditText
    private lateinit var resetButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        // Initialize Firebase Auth
        auth = Firebase.auth

        // Initialize Views
        emailEditText = findViewById(R.id.email_edit_text_forgot)
        resetButton = findViewById(R.id.reset_password_button)
        val backButton = findViewById<ImageButton>(R.id.back_button_forgot)

        // Reset Password Button Logic
        resetButton.setOnClickListener {
            sendPasswordResetEmail()
        }

        // Back Button Logic (Navigates back to Login)
        backButton.setOnClickListener {
            finish() // Simply closes this activity and returns to the previous one (LoginActivity)
        }
    }

    private fun sendPasswordResetEmail() {
        val email = emailEditText.text.toString().trim()

        if (email.isEmpty()) {
            emailEditText.error = "Email is required"
            return
        }

        // 1. Disable button and show progress (optional, but good for UX)
        resetButton.isEnabled = false

        // 2. Call the Firebase API to send the reset email
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                resetButton.isEnabled = true // Re-enable button
                if (task.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Password reset link sent to $email. Check your inbox!",
                        Toast.LENGTH_LONG
                    ).show()

                    // Navigate back to the login screen after success
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()

                } else {
                    // Show a detailed error message
                    val errorMsg = task.exception?.localizedMessage ?: "Failed to send reset email. Try again."
                    Toast.makeText(
                        this,
                        "Error: $errorMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}