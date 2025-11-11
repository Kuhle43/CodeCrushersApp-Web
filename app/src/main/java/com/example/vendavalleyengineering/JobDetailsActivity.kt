package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date // Used for type casting
import com.google.firebase.Timestamp // Import for Firestore Timestamp handling

class JobDetailsActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // UI elements
    private lateinit var jobIdTextView: TextView
    private lateinit var serviceTypeTextView: TextView
    private lateinit var jobStatusTextView: TextView
    private lateinit var jobDateTextView: TextView
    private lateinit var jobDescriptionTextView: TextView
    private lateinit var customerNameTextView: TextView
    private lateinit var customerAddressTextView: TextView
    private lateinit var markInProgressButton: Button
    private lateinit var markCompletedButton: Button
    private lateinit var contactCustomerButton: Button
    private lateinit var backButton: Button
    // 🌟 NEW: TextView for Booking Date
    private lateinit var bookingDateTextView: TextView

    // Data holders
    private var customerUid: String? = null
    private var customerName: String? = null
    private var assignedTechnicianUid: String? = null
    private var assignedTechnicianName: String? = null
    private var currentJobId: String? = null
    private var userRole: String = "customer" // Default role

    // 🌟 UPDATED: Date formatter for robust display (including time)
    private val displayDateFormatter = SimpleDateFormat("MMM dd, yyyy @ HH:mm", Locale.getDefault())
    // Note: jobDateTextView uses a different formatter, keeping both for now
    private val scheduledDateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())


    companion object {
        const val EXTRA_JOB_ID = "JOB_ID" // Must match key from JobHistoryActivity
        const val LOG_TAG = "JobDetailsActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_job_details)

        // 1. Initialize Views
        initializeViews()

        // 2. Get the Job ID
        currentJobId = intent.getStringExtra(EXTRA_JOB_ID)

        if (currentJobId == null || auth.currentUser == null) {
            Toast.makeText(this, "Error: Job ID or User not logged in.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // 3. Determine User Role and Fetch Job Data
        fetchUserRoleAndDetails(currentJobId!!)
    }

    // --- Initialization and Setup ---

    private fun initializeViews() {
        jobIdTextView = findViewById(R.id.job_id_text_view)
        serviceTypeTextView = findViewById(R.id.service_type_text_view)
        jobStatusTextView = findViewById(R.id.job_status_text_view)
        jobDateTextView = findViewById(R.id.job_date_text_view)
        jobDescriptionTextView = findViewById(R.id.job_description_text_view)
        customerNameTextView = findViewById(R.id.customer_name_text_view)
        customerAddressTextView = findViewById(R.id.customer_address_text_view)
        markInProgressButton = findViewById(R.id.mark_in_progress_button)
        markCompletedButton = findViewById(R.id.mark_completed_button)
        contactCustomerButton = findViewById(R.id.contact_customer_button)
        backButton = findViewById(R.id.button_detail_back)
        // 🌟 NEW: Initialize Booking Date TextView
        bookingDateTextView = findViewById(R.id.text_view_booking_date)
    }

    private fun setupButtonListeners() {
        // Back Button
        backButton.setOnClickListener { finish() }

        // Action Buttons (Only visible to Technicians)
        markInProgressButton.setOnClickListener { updateJobStatus("IN_PROGRESS") }
        markCompletedButton.setOnClickListener { updateJobStatus("COMPLETED") }

        // Chat Button
        contactCustomerButton.setOnClickListener {
            val recipientId: String
            val recipientName: String

            if (userRole == "customer") {
                // Customer chats with their assigned technician
                if (assignedTechnicianUid.isNullOrEmpty()) {
                    Toast.makeText(this, "No technician assigned yet. Cannot start chat.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                recipientId = assignedTechnicianUid!!
                recipientName = assignedTechnicianName ?: "Assigned Technician"

            } else { // Technician or Admin chats with the customer
                if (customerUid == null || customerName == null) {
                    Toast.makeText(this, "Customer details not loaded.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                recipientId = customerUid!!
                recipientName = customerName!!
            }

            launchMessagingActivity(recipientId, recipientName)
        }
    }

    // --- Data Fetching and Role-Based UI Logic ---

    private fun fetchUserRoleAndDetails(jobId: String) {
        db.collection("users").document(auth.currentUser!!.uid).get()
            .addOnSuccessListener { userDoc ->
                userRole = userDoc.getString("role") ?: "customer"

                // Now that the role is known, fetch the job details
                fetchJobDetails(jobId)
            }
            .addOnFailureListener {
                Log.e(LOG_TAG, "Failed to determine user role.", it)
                fetchJobDetails(jobId)
            }
    }

    private fun fetchJobDetails(jobId: String) {
        db.collection("jobs").document(jobId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val job = document.toObject(JobModel::class.java) ?: return@addOnSuccessListener

                    // Store all necessary details (Customer and Technician)
                    customerUid = job.customer_uid
                    customerName = job.customer_name
                    assignedTechnicianUid = job.assigned_technician_uid
                    assignedTechnicianName = job.assigned_technician_name

                    displayJobDetails(job, document.id, document.get("timestamp")) // 🌟 PASS TIMESTAMP HERE
                    // Set up listeners AFTER all data is populated
                    setupButtonListeners()

                } else {
                    Toast.makeText(this, "Job document does not exist.", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Error fetching job details: $e")
                Toast.makeText(this, "Failed to load job data.", Toast.LENGTH_LONG).show()
            }
    }

    private fun displayJobDetails(job: JobModel, documentId: String, bookingTimestamp: Any?) {
        // Display common details
        jobIdTextView.text = "Job ID: $documentId"
        serviceTypeTextView.text = "Service Type: ${job.service_type}"
        jobStatusTextView.text = "Status: ${job.status}"
        jobDescriptionTextView.text = "Description: ${job.description}"
        customerNameTextView.text = "Name: ${job.customer_name}"
        customerAddressTextView.text = "Address: ${job.location_address}"

        // 🌟 NEW: Display the Booking Date using the fetched timestamp 🌟
        if (bookingTimestamp != null) {
            val displayDate = when (bookingTimestamp) {
                is Date -> displayDateFormatter.format(bookingTimestamp)
                is Timestamp -> displayDateFormatter.format(bookingTimestamp.toDate())
                else -> "N/A"
            }
            bookingDateTextView.text = "Booked: $displayDate"
        } else {
            bookingDateTextView.text = "Booked: N/A (Data Missing)"
        }


        // Conditional UI based on role
        if (userRole == "technician") {
            // Technicians see status update buttons
            markInProgressButton.visibility = View.VISIBLE
            markCompletedButton.visibility = View.VISIBLE
        } else {
            // Customers/Admins do not see update buttons
            markInProgressButton.visibility = View.GONE
            markCompletedButton.visibility = View.GONE
        }
    }

    // --- Action Methods ---

    private fun launchMessagingActivity(recipientId: String, recipientName: String) {
        val intent = Intent(this, MessagingActivity::class.java).apply {
            putExtra("EXTRA_RECIPIENT_ID", recipientId)
            putExtra("EXTRA_RECIPIENT_NAME", recipientName)
        }
        startActivity(intent)
    }

    private fun updateJobStatus(newStatus: String) {
        db.collection("jobs").document(currentJobId!!)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(this, "Job marked as $newStatus", Toast.LENGTH_SHORT).show()
                // Update the UI immediately
                jobStatusTextView.text = "Status: $newStatus"

                // If COMPLETED, disable further action
                if (newStatus == "COMPLETED") {
                    markInProgressButton.isEnabled = false
                    markCompletedButton.isEnabled = false
                }
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Error updating status: $e")
                Toast.makeText(this, "Failed to update status.", Toast.LENGTH_SHORT).show()
            }
    }
}