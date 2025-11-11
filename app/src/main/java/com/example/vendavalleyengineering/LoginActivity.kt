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
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize Firebase Auth and Firestore
        auth = Firebase.auth
        db = FirebaseFirestore.getInstance()

        loginButton = findViewById(R.id.login_button_login)
        val forgotPasswordText = findViewById<TextView>(R.id.forgot_password_text_view_login)

        emailEditText = findViewById(R.id.email_edit_text_login)
        passwordEditText = findViewById(R.id.password_edit_text_login)

        loginButton.setOnClickListener {
            performLogin()
        }

        forgotPasswordText.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        // Removed the signUpText logic as requested.
    }

    private fun performLogin() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password.", Toast.LENGTH_SHORT).show()
            return
        }

        loginButton.isEnabled = false

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                loginButton.isEnabled = true

                if (task.isSuccessful) {
                    val userUid = auth.currentUser?.uid
                    if (userUid != null) {
                        // CRITICAL FIX: Load role and redirect *only* after successful sign-in
                        checkUserStatusAndRedirect(userUid)
                    } else {
                        Toast.makeText(this, "Login failed: User UID is missing.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Log.e("LoginActivity", "Authentication failed", task.exception)
                    Toast.makeText(
                        this,
                        "Authentication failed: ${task.exception?.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    /**
     * FIX: Unified function to check both account deactivation status and user role for correct navigation.
     */
    private fun checkUserStatusAndRedirect(uid: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (!document.exists()) {
                    Toast.makeText(this, "User profile not found. Please re-register.", Toast.LENGTH_LONG).show()
                    auth.signOut()
                    return@addOnSuccessListener
                }

                // Check 1: Deactivation Status (is_active)
                val isActive = document.getBoolean("is_active") ?: true

                if (!isActive) {
                    // ACCOUNT DEACTIVATED: Sign user out and block access
                    auth.signOut()
                    Toast.makeText(this,
                        "Login failed: Your account has been deactivated by an administrator.",
                        Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                // Check 2: User Role and Redirection
                val role = document.getString("role")

                if (role != null) {
                    when (role.toLowerCase()) {
                        "admin" -> {
                            startActivity(Intent(this, AdminDashboardActivity::class.java))
                            finish()
                        }
                        "technician" -> {
                            startActivity(Intent(this, TechnicianDashboardActivity::class.java))
                            finish()
                        }
                        "customer" -> {
                            startActivity(Intent(this, CustomerDashboardActivity::class.java))
                            finish()
                        }
                        else -> {
                            Toast.makeText(this, "Unknown user role: $role.", Toast.LENGTH_LONG).show()
                            auth.signOut()
                        }
                    }
                } else {
                    Toast.makeText(this, "User role field not found in database document.", Toast.LENGTH_LONG).show()
                    auth.signOut()
                }
            }
            .addOnFailureListener { e ->
                // This indicates a security rule failure on the /users collection read.
                Log.e("LoginActivity", "Failed to retrieve user data.", e)
                Toast.makeText(this, "Failed to retrieve user data. Check rules and database setup.", Toast.LENGTH_LONG).show()
                auth.signOut()
            }
    }

    public override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        if(currentUser != null){
            // If you uncomment this, ensure the app doesn't crash if the user document is missing.
            // checkUserStatusAndRedirect(currentUser.uid)
        }
    }
}