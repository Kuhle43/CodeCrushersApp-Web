package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth // Import for Firebase.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase // Import for Firebase.auth

class CustomerDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore // Added Firestore initialization

    // UI elements
    private lateinit var welcomeMessageTextView: TextView
    private lateinit var cardBookService: CardView
    private lateinit var cardServiceStatus: CardView
    private lateinit var cardContactSupport: CardView
    private lateinit var cardMessageTechnician: CardView
    private lateinit var cardAboutUs: CardView
    private lateinit var buttonProfile: Button
    private lateinit var logoutButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_dashboard)

        // Initialize Firebase
        auth = Firebase.auth
        db = FirebaseFirestore.getInstance() // Initialize Firestore

        // Initialize Views
        welcomeMessageTextView = findViewById(R.id.welcome_message_text_view)
        cardBookService = findViewById(R.id.card_book_service)
        cardServiceStatus = findViewById(R.id.card_service_status)
        cardContactSupport = findViewById(R.id.card_contact_support)
        cardMessageTechnician = findViewById(R.id.card_message_technician)
        cardAboutUs = findViewById(R.id.card_about_us)
        buttonProfile = findViewById(R.id.button_profile)
        logoutButton = findViewById(R.id.logout_button)

        // 🌟 CORE FEATURE: Load the user's name 🌟
        loadCustomerName()

        // --- Setup Listeners ---

        // Book Service Click
        cardBookService.setOnClickListener {
            Toast.makeText(this, "Book Service Clicked", Toast.LENGTH_SHORT).show()
            // Using BookNowActivity based on your previous code snippet
            startActivity(Intent(this, BookNowActivity::class.java))
        }

        // View Service Status Click
        cardServiceStatus.setOnClickListener {
            Toast.makeText(this, "View Service Status Clicked", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ServiceStatusActivity::class.java))
        }

        // Contact Support Click
        cardContactSupport.setOnClickListener {
            Toast.makeText(this, "Contact Support Clicked", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ContactSupportActivity::class.java))
        }

        // Message Technician Click (Using ChatListActivity as in the second snippet)
        cardMessageTechnician.setOnClickListener {
            Toast.makeText(this, "Opening messages...", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, ChatListActivity::class.java))
        }

        // About Us Click
        cardAboutUs.setOnClickListener {
            startActivity(Intent(this, AboutUsActivity::class.java))
        }

        // Go to Profile Click
        buttonProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Logout Logic
        logoutButton.setOnClickListener {
            performLogout()
        }
    }

    /**
     * Fetches the customer's name from Firestore and updates the welcome message.
     */
    private fun loadCustomerName() {
        val currentUserId = auth.currentUser?.uid
        if (currentUserId != null) {
            // Access the 'users' collection and the document matching the current user's UID
            db.collection("users").document(currentUserId)
                .get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        // Assuming the user's name is stored in a field named "name"
                        val name = document.getString("name")
                        if (!name.isNullOrEmpty()) {
                            // Update the TextView with the personalized welcome message
                            welcomeMessageTextView.text = "Welcome, $name!"
                        } else {
                            // Fallback if the name field is missing/empty
                            welcomeMessageTextView.text = "Welcome, Customer!"
                        }
                    }
                }
                .addOnFailureListener {
                    // Fallback on error (e.g., network issue)
                    welcomeMessageTextView.text = "Welcome, Customer!"
                }
        } else {
            // Fallback if the user is somehow not logged in
            welcomeMessageTextView.text = "Welcome, Customer!"
        }
    }

    /**
     * Handles Firebase sign out and navigates the user back to the main page.
     */
    private fun performLogout() {
        auth.signOut()
        Toast.makeText(this, "Logged out successfully.", Toast.LENGTH_SHORT).show()

        // Navigate back to the main entry screen
        val intent = Intent(this, MainActivity::class.java)

        // Clear activity stack to prevent the user from pressing 'back' to return to the dashboard
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}