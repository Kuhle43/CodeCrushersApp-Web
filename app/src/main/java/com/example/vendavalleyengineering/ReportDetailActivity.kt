package com.example.vendavalleyengineering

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

class ReportDetailActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var reportId: String
    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())

    // UI elements
    private lateinit var reportTitleTextView: TextView
    private lateinit var jobIdTextView: TextView
    private lateinit var technicianTextView: TextView
    private lateinit var submittedDateTextView: TextView
    private lateinit var summaryTextView: TextView
    private lateinit var statusTextView: TextView

    // Admin Action Buttons
    private lateinit var approveButton: Button
    private lateinit var rejectButton: Button
    private lateinit var backButton: Button

    companion object {
        const val LOG_TAG = "ReportDetailActivity"
        const val EXTRA_REPORT_ID = "REPORT_ID" // Matches the key used in the adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_detail) // XML layout to be created next

        // 1. Get the Report ID
        reportId = intent.getStringExtra(EXTRA_REPORT_ID) ?: run {
            Toast.makeText(this, "Error: Report ID not provided.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // 2. Initialize Views
        initializeViews()

        // 3. Setup Listeners
        setupListeners()

        // 4. Fetch Data
        fetchReportDetails(reportId)
    }

    private fun initializeViews() {
        reportTitleTextView = findViewById(R.id.detail_report_title)
        jobIdTextView = findViewById(R.id.detail_job_id)
        technicianTextView = findViewById(R.id.detail_technician_name)
        submittedDateTextView = findViewById(R.id.detail_submitted_date)
        summaryTextView = findViewById(R.id.detail_report_summary)
        statusTextView = findViewById(R.id.detail_report_status)

        approveButton = findViewById(R.id.button_approve_report)
        rejectButton = findViewById(R.id.button_reject_report)
        backButton = findViewById(R.id.button_report_back)
    }

    private fun setupListeners() {
        backButton.setOnClickListener { finish() }

        approveButton.setOnClickListener {
            updateReportStatus("Approved")
        }

        rejectButton.setOnClickListener {
            // A real app might show a dialog to capture the reason for rejection
            updateReportStatus("Rejected")
        }
    }

    // ---------------------------------------------------------------------
    // Data Management
    // ---------------------------------------------------------------------

    private fun fetchReportDetails(id: String) {
        db.collection("reports").document(id).get()
            .addOnSuccessListener { document ->
                val report = document.toObject(ReportModel::class.java)
                if (report != null) {
                    displayReportData(report)
                    updateButtonVisibility(report.status)
                } else {
                    Toast.makeText(this, "Report not found.", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Error fetching report details: $e")
                Toast.makeText(this, "Failed to load report data.", Toast.LENGTH_LONG).show()
                finish()
            }
    }

    private fun displayReportData(report: ReportModel) {
        reportTitleTextView.text = report.reportType
        jobIdTextView.text = "Job ID: ${report.jobId}"
        technicianTextView.text = "Technician: ${report.technicianName}"

        val dateString = report.timestamp?.let { dateFormatter.format(it) } ?: "N/A"
        submittedDateTextView.text = "Submitted: $dateString"

        // Display the full content/summary of the report
        summaryTextView.text = report.summary

        statusTextView.text = "Status: ${report.status}"
    }

    // ---------------------------------------------------------------------
    // Admin Action Logic
    // ---------------------------------------------------------------------

    private fun updateReportStatus(newStatus: String) {
        db.collection("reports").document(reportId)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(this, "Report marked as $newStatus.", Toast.LENGTH_SHORT).show()
                // Update UI and button visibility
                statusTextView.text = "Status: $newStatus"
                updateButtonVisibility(newStatus)
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Error updating status: $e")
                Toast.makeText(this, "Failed to update report status.", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateButtonVisibility(status: String) {
        // Only show approve/reject buttons if the report is pending review
        val pendingReview = status.equals("Submitted", ignoreCase = true) ||
                status.equals("Pending Approval", ignoreCase = true)

        if (pendingReview) {
            approveButton.visibility = View.VISIBLE
            rejectButton.visibility = View.VISIBLE
        } else {
            // Once approved/rejected, hide the action buttons
            approveButton.visibility = View.GONE
            rejectButton.visibility = View.GONE
        }
    }
}