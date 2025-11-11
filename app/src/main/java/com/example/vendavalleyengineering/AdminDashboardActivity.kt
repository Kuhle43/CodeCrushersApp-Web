package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton // 🌟 NEW IMPORT
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    // Dashboard Stat TextViews
    private lateinit var totalBookingsText: TextView
    private lateinit var pendingJobsText: TextView
    private lateinit var techniciansOnlineText: TextView

    // 🌟 NEW: Profile Icon
    private lateinit var profileIcon: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        auth = Firebase.auth

        // Initialize TextViews for Metrics
        totalBookingsText = findViewById(R.id.total_bookings_text)
        pendingJobsText = findViewById(R.id.pending_jobs_text)
        techniciansOnlineText = findViewById(R.id.technicians_online_text)

        // Initialize Buttons and ImageButton
        profileIcon = findViewById(R.id.profile_icon) // 🌟 INITIALIZE PROFILE ICON
        val viewAllBookingsButton: Button = findViewById(R.id.view_all_bookings_button)
        val assignJobsButton: Button = findViewById(R.id.assign_jobs_button)
        val manageUsersButton: Button = findViewById(R.id.manage_users_button)
        val viewReportsButton: Button = findViewById(R.id.view_reports_button)
        val logoutButton: Button = findViewById(R.id.logout_button)

        // 1. Load Metrics when the activity starts
        fetchDashboardMetrics()

        // 2. Set Navigation Click Listeners

        // 🌟 NEW LISTENER: Profile Icon Click
        profileIcon.setOnClickListener {
            // Navigate the Admin to the Profile Activity
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        viewAllBookingsButton.setOnClickListener {
            startActivity(Intent(this, AllBookingsActivity::class.java))
        }

        assignJobsButton.setOnClickListener {
            startActivity(Intent(this, AssignJobsActivity::class.java))
        }

        manageUsersButton.setOnClickListener {
            startActivity(Intent(this, ManageUsersActivity::class.java))
        }

        viewReportsButton.setOnClickListener {
            // This is the call that leads to the crash
            startActivity(Intent(this, ViewReportsActivity::class.java))
        }

        logoutButton.setOnClickListener {
            performLogout()
        }
    }

    // --- Firestore Logic for Metrics ---

    private fun fetchDashboardMetrics() {
        // A. Total Bookings Count
        db.collection("jobs").get().addOnSuccessListener { snapshot ->
            totalBookingsText.text = snapshot.size().toString() // Set only the number for the card view
        }.addOnFailureListener {
            totalBookingsText.text = "Err"
        }

        // B. Pending Jobs Count (Status = "Pending")
        db.collection("jobs")
            .whereEqualTo("status", "Pending")
            .get()
            .addOnSuccessListener { snapshot ->
                pendingJobsText.text = snapshot.size().toString()
            }.addOnFailureListener {
                pendingJobsText.text = "Err"
            }

        // C. Technicians Online Count (FIXED QUERY)
        db.collection("users")
            .whereEqualTo("role", "technician")
            .whereEqualTo("isOnline", true) // ⬅️ NOW CORRECTLY QUERIES FOR TRUE
            .get()
            .addOnSuccessListener { snapshot ->
                techniciansOnlineText.text = snapshot.size().toString()
            }.addOnFailureListener {
                techniciansOnlineText.text = "Err"
            }
    }

    // --- Logout Logic ---

    private fun performLogout() {
        auth.signOut()
        Toast.makeText(this, "Admin logged out.", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}