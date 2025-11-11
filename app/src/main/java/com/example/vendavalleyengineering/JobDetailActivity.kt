package com.example.vendavalleyengineering

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

class JobDetailActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    private val availableTechnicians = mutableListOf<TechnicianModel>()

    // UI elements
    private lateinit var jobIdTextView: TextView
    private lateinit var serviceTypeTextView: TextView
    private lateinit var jobStatusTextView: TextView
    private lateinit var jobDescriptionTextView: TextView
    private lateinit var jobDateTextView: TextView
    private lateinit var customerNameTextView: TextView
    private lateinit var customerPhoneTextView: TextView
    private lateinit var customerEmailTextView: TextView
    private lateinit var customerAddressTextView: TextView
    private lateinit var assignedTechTextView: TextView

    private lateinit var assignTechButton: Button
    private lateinit var markInProgressButton: Button
    private lateinit var markCompletedButton: Button
    private lateinit var contactCustomerButton: Button
    private lateinit var backButton: Button

    // Variables for data and state
    private var customerUid: String? = null
    private var customerName: String? = null
    private lateinit var currentJobId: String
    private var currentJobStatus: String = "Pending"

    companion object {
        const val EXTRA_JOB_ID = "JOB_ID"
        const val LOG_TAG = "AdminJobDetail"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_job_detail) // Ensure this layout supports all required IDs

        currentJobId = intent.getStringExtra(EXTRA_JOB_ID) ?: run {
            Toast.makeText(this, "Error: Job ID not provided.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        initializeViews()
        setupButtonListeners()

        fetchJobDetails(currentJobId)
        fetchAvailableTechnicians() // Load technicians in parallel
    }

    // ---------------------------------------------------------------------
    // Initialization & Setup
    // ---------------------------------------------------------------------

    private fun initializeViews() {
        // Find all UI elements (using Admin-focused IDs from the previous combined step)
        jobIdTextView = findViewById(R.id.detail_job_id)
        serviceTypeTextView = findViewById(R.id.detail_service_type)
        jobStatusTextView = findViewById(R.id.detail_status_text)
        jobDescriptionTextView = findViewById(R.id.detail_description)
        jobDateTextView = findViewById(R.id.detail_scheduled_date)
        customerNameTextView = findViewById(R.id.detail_customer_name)
        assignedTechTextView = findViewById(R.id.detail_assigned_tech)

        // Assuming customer contact info views exist in your layout
        customerPhoneTextView = findViewById(R.id.customer_phone_text_view)
        customerEmailTextView = findViewById(R.id.customer_email_text_view)
        customerAddressTextView = findViewById(R.id.customer_address_text_view)

        // Action Buttons
        assignTechButton = findViewById(R.id.button_assign_technician)
        markInProgressButton = findViewById(R.id.mark_in_progress_button)
        markCompletedButton = findViewById(R.id.mark_completed_button)
        contactCustomerButton = findViewById(R.id.contact_customer_button)
        backButton = findViewById(R.id.button_back_to_list)
    }

    private fun setupButtonListeners() {
        backButton.setOnClickListener { finish() }

        // 1. ASSIGN TECHNICIAN (Admin Action)
        assignTechButton.setOnClickListener {
            if (availableTechnicians.isEmpty()) {
                Toast.makeText(this, "No technicians available.", Toast.LENGTH_SHORT).show()
            } else {
                showTechnicianSelectionDialog()
            }
        }

        // 2. STATUS UPDATE: IN PROGRESS
        markInProgressButton.setOnClickListener {
            updateJobStatus("In Progress")
        }

        // 3. STATUS UPDATE: COMPLETED
        markCompletedButton.setOnClickListener {
            updateJobStatus("Completed")
        }

        // 4. CONTACT CUSTOMER
        contactCustomerButton.setOnClickListener {
            if (customerUid != null && customerName != null) {
                launchMessagingActivity(customerUid!!, customerName!!)
            } else {
                Toast.makeText(this, "Customer details unavailable for chat.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ---------------------------------------------------------------------
    // Data Fetching & Display
    // ---------------------------------------------------------------------

    private fun fetchJobDetails(jobId: String) {
        db.collection("jobs").document(jobId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    customerUid = document.getString("customer_uid")
                    customerName = document.getString("customer_name")
                    currentJobStatus = document.getString("status") ?: "Pending"

                    // Display all job and customer details
                    jobIdTextView.text = "Job ID: ${document.id}"
                    serviceTypeTextView.text = "Service: ${document.getString("service_type")}"
                    jobDescriptionTextView.text = "Description: ${document.getString("description")}"
                    customerNameTextView.text = "Customer: ${customerName}"
                    assignedTechTextView.text = "Technician: ${document.getString("assigned_technician_name") ?: "Unassigned"}"

                    val date = document.getDate("scheduled_date")
                    jobDateTextView.text = "Scheduled: ${date?.let { dateFormatter.format(it) } ?: "N/A"}"
                    jobStatusTextView.text = "Status: $currentJobStatus"

                    // Customer contact info
                    customerPhoneTextView.text = "Phone: ${document.getString("customer_phone") ?: "N/A"}"
                    customerEmailTextView.text = "Email: ${document.getString("customer_email") ?: "N/A"}"
                    customerAddressTextView.text = "Address: ${document.getString("customer_address") ?: "N/A"}"

                    updateButtonVisibility(currentJobStatus)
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

    private fun fetchAvailableTechnicians() {
        db.collection("users")
            .whereEqualTo("role", "technician")
            .get()
            .addOnSuccessListener { result ->
                availableTechnicians.clear()
                for (document in result) {
                    val tech = TechnicianModel(
                        uid = document.id,
                        name = document.getString("name") ?: "N/A"
                    )
                    availableTechnicians.add(tech)
                }
            }
    }

    // ---------------------------------------------------------------------
    // Admin Action Logic
    // ---------------------------------------------------------------------

    private fun updateButtonVisibility(status: String) {
        // Assignment is only possible if the job is 'Pending'
        assignTechButton.visibility = if (status == "Pending") View.VISIBLE else View.GONE

        // 'In Progress' button shows only if it's 'Assigned'
        markInProgressButton.visibility = if (status == "Assigned") View.VISIBLE else View.GONE

        // 'Completed' button shows if it's 'In Progress'
        markCompletedButton.visibility = if (status == "In Progress") View.VISIBLE else View.GONE
    }

    private fun updateJobStatus(newStatus: String) {
        db.collection("jobs").document(currentJobId)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(this, "Job marked as $newStatus", Toast.LENGTH_SHORT).show()
                // Update UI state
                jobStatusTextView.text = "Status: $newStatus"
                currentJobStatus = newStatus
                updateButtonVisibility(newStatus)
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Error updating status: $e")
                Toast.makeText(this, "Failed to update status.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showTechnicianSelectionDialog() {
        val techNames = availableTechnicians.map { it.name }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Assign Job to Technician")
            .setItems(techNames) { dialog, which ->
                val selectedTech = availableTechnicians[which]
                assignTechnicianToJob(selectedTech)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }
            .show()
    }

    private fun assignTechnicianToJob(technician: TechnicianModel) {
        val updateData = mapOf(
            "assigned_technician_uid" to technician.uid,
            "assigned_technician_name" to technician.name,
            "status" to "Assigned" // Auto-set status upon assignment
        )

        db.collection("jobs").document(currentJobId).update(updateData)
            .addOnSuccessListener {
                Toast.makeText(this, "Job successfully assigned to ${technician.name}.", Toast.LENGTH_LONG).show()
                // Update UI state
                currentJobStatus = "Assigned"
                assignedTechTextView.text = "Technician: ${technician.name}"
                updateButtonVisibility("Assigned")
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Assignment failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun launchMessagingActivity(recipientId: String, recipientName: String) {
        // NOTE: This requires you to create the MessagingActivity.kt file
        val intent = Intent(this, MessagingActivity::class.java).apply {
            putExtra(MessagingActivity.EXTRA_RECIPIENT_ID, recipientId)
            putExtra(MessagingActivity.EXTRA_RECIPIENT_NAME, recipientName)
        }
        startActivity(intent)
    }
}