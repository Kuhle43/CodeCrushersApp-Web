package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // Input Fields
    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Initialize Firebase Auth and Firestore
        auth = Firebase.auth
        db = FirebaseFirestore.getInstance()

        val registerButton = findViewById<Button>(R.id.register_button_register)
        val loginText = findViewById<TextView>(R.id.login_text_view_register)

        // Get EditText fields
        nameEditText = findViewById(R.id.name_edit_text_register)
        emailEditText = findViewById(R.id.email_edit_text_register)
        passwordEditText = findViewById(R.id.password_edit_text_register)
        confirmPasswordEditText = findViewById(R.id.confirm_password_edit_text_register)

        registerButton.setOnClickListener {
            performRegistration()
        }

        loginText.setOnClickListener {
            // Navigate to Login page
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    public override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        // Only update UI if the user is already logged in (e.g., app restart)
        updateUI(currentUser)
    }

    private fun updateUI(user: FirebaseUser?) {
        // Redirects ALREADY logged-in users to their appropriate dashboard
        if (user != null) {
            // A function in your LoginActivity or MainActivity should handle the role check
            // For now, we'll assume a direct route to customer dashboard for simplicity
            val intent = Intent(this, CustomerDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun performRegistration() {
        val name = nameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val confirmPassword = confirmPasswordEditText.text.toString().trim()

        // 1. Validation Checks (Name, Email, Password, Confirmation)
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_LONG).show()
            confirmPasswordEditText.error = "Passwords must match."
            return
        }

        // 2. Password Policy Checks (Strictly 8 characters and complexity)
        if (password.length != 8) {
            val lengthMessage = "Password must be exactly 8 characters long."
            Toast.makeText(this, lengthMessage, Toast.LENGTH_LONG).show()
            passwordEditText.error = lengthMessage
            return
        }

        if (!isValidPasswordComplexity(password)) {
            val message = "Password must contain at least one number or one special character."
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            passwordEditText.error = message
            return
        }

        findViewById<Button>(R.id.register_button_register).isEnabled = false

        // 3. Call Firebase Registration API
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                findViewById<Button>(R.id.register_button_register).isEnabled = true

                if (task.isSuccessful) {
                    val user = auth.currentUser

                    // 4. Save User Data to Firestore (including the name)
                    user?.let {
                        saveUserToFirestore(it.uid, email, name)
                    }

                    // 🌟 CORRECTED NAVIGATION 🌟
                    // Registration successful, send user to the Login screen
                    Toast.makeText(this, "Registration successful! Please log in.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                } else {
                    // Registration failed
                    val errorMsg = task.exception?.localizedMessage ?: "Registration failed."
                    Toast.makeText(this, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }
    }

    /**
     * Saves user profile data to Firestore, including the name, and sets default profile fields.
     */
    private fun saveUserToFirestore(uid: String, email: String, name: String) {
        val userMap = hashMapOf(
            "email" to email,
            "name" to name,
            "role" to "customer", // Default role
            "phone" to "",
            "address" to "",
            "profileImageUrl" to ""
        )

        db.collection("users")
            .document(uid)
            .set(userMap)
            .addOnFailureListener { e ->
                Log.e("RegisterActivity", "Firestore save failed: ${e.message}")
                Toast.makeText(this, "Profile data save error. Please check your internet.", Toast.LENGTH_LONG).show()
            }
    }

    /**
     * Validates the password based on complexity rules.
     */
    private fun isValidPasswordComplexity(password: String): Boolean {
        val containsNumber = password.contains(Regex(".*[0-9].*"))
        val containsSpecialChar = password.contains(Regex(".*[^a-zA-Z0-9\\s].*"))
        return containsNumber || containsSpecialChar
    }
}