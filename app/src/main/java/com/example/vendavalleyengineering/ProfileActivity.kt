package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var profilePicture: ImageView

    // 🌟 1. Variable to store the user's role (NEW)
    private var userRole: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // 1. Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // 2. Initialize UI components
        profilePicture = findViewById(R.id.profile_picture)

        // 3. Setup listeners
        setupButtonListeners()

        // Set click listener for the profile picture
        profilePicture.setOnClickListener {
            showProfilePictureOptionsDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        // Crucial step: Load the profile data every time the activity comes to the foreground.
        loadUserProfileData()
    }

    /**
     * Fetches the current user's data from Firebase Firestore and updates the UI.
     */
    private fun loadUserProfileData() {
        val currentUserId = auth.currentUser?.uid
        if (currentUserId == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("users").document(currentUserId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val userName = document.getString("name") ?: "N/A"
                    val userEmail = document.getString("email") ?: auth.currentUser?.email ?: "N/A"
                    val userPhone = document.getString("phone") ?: "N/A"
                    val userAddress = document.getString("address") ?: "N/A"
                    val imageUrl = document.getString("profileImageUrl")

                    // 🌟 2. Retrieve and store the user role (CORRECTED INTEGRATION)
                    userRole = document.getString("role")

                    // --- Update UI Elements ---
                    try {
                        findViewById<TextView>(R.id.profile_name_text_view).text = "Name: $userName"
                        findViewById<TextView>(R.id.profile_email_text_view).text = "Email: $userEmail"
                        findViewById<TextView>(R.id.profile_phone_text_view).text = "Phone: $userPhone"
                        findViewById<TextView>(R.id.profile_address_text_view).text = "Address: $userAddress"

                        // Load profile image using Glide
                        if (!imageUrl.isNullOrEmpty()) {
                            Glide.with(this)
                                .load(imageUrl)
                                .placeholder(R.drawable.profile_placeholder)
                                .into(profilePicture)
                        } else {
                            profilePicture.setImageResource(R.drawable.profile_placeholder)
                        }

                    } catch (e: Exception) {
                        Log.e("ProfileActivity", "Error setting profile data: ${e.message}")
                    }
                } else {
                    Log.w("ProfileActivity", "User document not found in Firestore.")
                    Toast.makeText(this, "Profile data incomplete. Please edit.", Toast.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener { e ->
                Log.e("ProfileActivity", "Error loading profile data: ${e.message}")
                Toast.makeText(this, "Failed to load profile data.", Toast.LENGTH_SHORT).show()
            }
    }

    /**
     * Shows a dialog with options for editing the profile picture or details.
     */
    private fun showProfilePictureOptionsDialog() {
        val options = arrayOf("Edit Profile Details", "Change Picture", "Cancel")

        AlertDialog.Builder(this)
            .setTitle("Profile Actions")
            .setItems(options) { dialog, which ->
                when (which) {
                    0, 1 -> {
                        // Option 1 & 2: Both lead to EditProfileActivity, passing the role
                        // 🌟 3. Pass the determined role as an extra (CORRECTED INTEGRATION)
                        val intent = Intent(this, EditProfileActivity::class.java).apply {
                            putExtra("USER_ROLE", userRole)
                        }
                        startActivity(intent)
                    }
                    2 -> {
                        // Option 3: Cancel (do nothing)
                        dialog.dismiss()
                    }
                }
            }
            .show()
    }

    /**
     * Navigates back to the correct dashboard based on the user's role.
     */
    private fun navigateToDashboard() {
        val destinationActivity = when (userRole?.toLowerCase()) {
            "admin" -> AdminDashboardActivity::class.java
            "technician" -> TechnicianDashboardActivity::class.java
            "customer" -> CustomerDashboardActivity::class.java
            else -> MainActivity::class.java // Fallback to main screen
        }

        val intent = Intent(this, destinationActivity)
        startActivity(intent)
        finish()
    }


    /**
     * Sets up click listeners for all interactive elements (buttons).
     */
    private fun setupButtonListeners() {
        val editProfileButton = findViewById<Button>(R.id.edit_profile_button)
        val backToDashboardButton = findViewById<Button>(R.id.back_to_dashboard_button)
        val logoutButton = findViewById<Button>(R.id.logout_button)

        // Navigate to the Edit Profile screen
        editProfileButton.setOnClickListener {
            // 🌟 3. Pass the determined role as an extra (CORRECTED INTEGRATION)
            val intent = Intent(this, EditProfileActivity::class.java).apply {
                putExtra("USER_ROLE", userRole)
            }
            startActivity(intent)
        }

        // Handle navigation back to the correct dashboard based on role
        backToDashboardButton.setOnClickListener {
            navigateToDashboard()
        }

        // Handle the logout process
        logoutButton.setOnClickListener {
            auth.signOut() // Clears the Firebase session

            // Navigate to the main/login screen
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}