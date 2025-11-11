package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase

class TechnicianDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // UI element declarations
    private lateinit var welcomeMessageTextView: TextView
    private lateinit var profileButton: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_technician_dashboard) // Assuming a card-based layout

        // Initialize Firebase
        auth = Firebase.auth
        db = FirebaseFirestore.getInstance()

        // 1. Initialize Views (Header and Cards)
        welcomeMessageTextView = findViewById(R.id.welcome_message_tech_text_view)
        profileButton = findViewById(R.id.button_profile_tech)

        val assignedJobsCard: RelativeLayout = findViewById(R.id.card_assigned_jobs)
        val completedJobsCard: RelativeLayout = findViewById(R.id.card_completed_jobs)
        val viewMessagesCard: RelativeLayout = findViewById(R.id.card_view_messages)
        val reportIssueCard: RelativeLayout = findViewById(R.id.card_report_issue)
        val logOutCard: RelativeLayout = findViewById(R.id.card_log_out)

        // 2. Load User Data (for personalized welcome)
        loadTechnicianName()

        // 3. Set Online Status on App Start
        updateOnlineStatus(true)

        // 4. Setup Click Listeners for Navigation

        profileButton.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // Navigates to a separate list view activity using the JobAdapter
        assignedJobsCard.setOnClickListener {
            startActivity(Intent(this, AssignedJobsActivity::class.java))
        }

        completedJobsCard.setOnClickListener {
            startActivity(Intent(this, CompletedJobsActivity::class.java))
        }

        viewMessagesCard.setOnClickListener {
            startActivity(Intent(this, ChatListActivity::class.java))
        }

        reportIssueCard.setOnClickListener {
            startActivity(Intent(this, ReportIssueActivity::class.java))
        }

        logOutCard.setOnClickListener {
            performLogout()
        }
    }

    override fun onDestroy() {
        // Set Offline Status when the Activity is Destroyed
        updateOnlineStatus(false)
        super.onDestroy()
    }

    /**
     * Updates the technician's 'isOnline' status in the database.
     */
    private fun updateOnlineStatus(isOnline: Boolean) {
        val userId = auth.currentUser?.uid ?: return

        val statusUpdate = hashMapOf<String, Any>(
            "isOnline" to isOnline,
            "lastSeen" to System.currentTimeMillis()
        )

        db.collection("users").document(userId)
            .update(statusUpdate)
            .addOnSuccessListener {
                Log.d("StatusUpdate", "Technician status set to $isOnline")
            }
            .addOnFailureListener { e ->
                Log.e("StatusUpdate", "Failed to set status: $isOnline. Error: ${e.message}")
            }
    }

    /**
     * Fetches the technician's name from Firestore for the welcome message.
     */
    private fun loadTechnicianName() {
        val currentUserId = auth.currentUser?.uid
        if (currentUserId != null) {
            db.collection("users").document(currentUserId)
                .get()
                .addOnSuccessListener { document ->
                    val name = document.getString("name") ?: "Technician"
                    welcomeMessageTextView.text = "Welcome, $name!"
                }
                .addOnFailureListener {
                    welcomeMessageTextView.text = "Welcome, Technician!"
                }
        } else {
            welcomeMessageTextView.text = "Welcome, Technician!"
        }
    }

    /**
     * Handles Firebase sign out, sets status to offline, and navigates the user back to the main page.
     */
    private fun performLogout() {
        // Set status to offline before signing out
        updateOnlineStatus(false)

        auth.signOut()
        Toast.makeText(this, "Logged out successfully.", Toast.LENGTH_SHORT).show()

        // Navigate back to the main entry screen (assuming MainActivity is the entry point)
        val intent = Intent(this, MainActivity::class.java)

        // Clear activity stack
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}