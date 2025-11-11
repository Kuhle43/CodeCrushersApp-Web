package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

class CustomerServiceStatusActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    // UI elements
    private lateinit var jobStatusTextView: TextView
    private lateinit var serviceTypeTextView: TextView
    private lateinit var technicianNameDisplay: TextView
    private lateinit var contactTechnicianButton: Button

    // Data needed for chat and status
    private var technicianUid: String? = null
    private var technicianName: String? = null
    private var currentJobId: String? = null

    companion object {
        const val EXTRA_JOB_ID = "customer_extra_job_id"
        // Key used to reference the specific Technician Name TextView in the layout
        const val LOG_TAG = "ServiceStatusActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ⬅️ Requires XML layout: activity_customer_service_status.xml (renamed from job_details)
        setContentView(R.layout.activity_customer_service_status)

        auth = FirebaseAuth.getInstance()

        // Initialize UI components (ensure these IDs exist in the XML below)
        jobStatusTextView = findViewById(R.id.job_status_textview)
        serviceTypeTextView = findViewById(R.id.service_type_text_view)
        technicianNameDisplay = findViewById(R.id.technician_name_display)
        contactTechnicianButton = findViewById(R.id.contact_technician_button)

        // Get the Job ID passed from the history screen
        currentJobId = intent.getStringExtra(EXTRA_JOB_ID)

        if (currentJobId != null) {
            fetchJobDetailsAndSetupChat(currentJobId!!)
        } else {
            Toast.makeText(this, "Service not specified.", Toast.LENGTH_LONG).show()
            finish()
        }

        // Setup the Contact Technician button listener
        contactTechnicianButton.setOnClickListener {
            if (technicianUid != null && technicianName != null) {
                launchMessagingActivity(technicianUid!!, technicianName!!)
            } else {
                Toast.makeText(this, "Technician details not available yet.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchJobDetailsAndSetupChat(jobId: String) {
        db.collection("jobs").document(jobId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // CRITICAL: Fetch the technician's UID and Name for chat
                    technicianUid = document.getString("assigned_technician_uid")
                    technicianName = document.getString("assigned_technician_name") ?: "VVE Technician"

                    // Update UI elements
                    jobStatusTextView.text = "Status: ${document.getString("status")}"
                    serviceTypeTextView.text = "Service: ${document.getString("service_type")}"
                    technicianNameDisplay.text = "Technician: $technicianName"

                    if (technicianUid.isNullOrEmpty()) {
                        contactTechnicianButton.isEnabled = false
                        contactTechnicianButton.text = "Technician Not Assigned"
                    } else {
                        contactTechnicianButton.isEnabled = true
                        contactTechnicianButton.text = "Message $technicianName"
                    }
                } else {
                    Toast.makeText(this, "Service record not found.", Toast.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load service data.", Toast.LENGTH_LONG).show()
            }
    }

    private fun launchMessagingActivity(recipientId: String, recipientName: String) {
        val currentUserId = auth.currentUser?.uid ?: return

        val intent = Intent(this, MessagingActivity::class.java).apply {
            // The customer is the sender; the technician is the recipient
            putExtra(MessagingActivity.EXTRA_RECIPIENT_ID, recipientId)
            putExtra(MessagingActivity.EXTRA_RECIPIENT_NAME, recipientName)
        }
        startActivity(intent)
    }
}