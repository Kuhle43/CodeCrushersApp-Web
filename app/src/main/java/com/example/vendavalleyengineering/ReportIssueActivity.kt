package com.example.vendavalleyengineering

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log

class ReportIssueActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var submitButton: Button
    private lateinit var backButton: Button

    // Placeholder value for reports not associated with a specific Job
    private val PLACEHOLDER_JOB_ID = "N/A"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report_issue)

        auth = FirebaseAuth.getInstance()

        // Initialize UI elements
        titleInput = findViewById(R.id.issue_title_input)
        descriptionInput = findViewById(R.id.issue_description_input)
        submitButton = findViewById(R.id.submit_issue_button)
        backButton = findViewById(R.id.back_button)

        submitButton.setOnClickListener {
            submitReport()
        }

        backButton.setOnClickListener {
            finish() // Go back to the previous screen
        }
    }

    private fun submitReport() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val currentUser = auth.currentUser

        if (currentUser == null) {
            Toast.makeText(this, "Authentication error. Please log in again.", Toast.LENGTH_LONG).show()
            return
        }

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill in both the title and description.", Toast.LENGTH_SHORT).show()
            return
        }

        // Disable button to prevent multiple submissions
        submitButton.isEnabled = false
        submitButton.text = "Submitting..."

        val reporterUid = currentUser.uid

        // 1. Fetch the user's name from the 'users' collection
        db.collection("users").document(reporterUid).get()
            .addOnSuccessListener { userDocument ->
                val reporterName = userDocument.getString("name") ?:
                userDocument.getString("fullName") ?:
                "Technician (${reporterUid.substring(0, 4)}...)"

                // 2. Proceed with submission now that we have the name
                saveReportToFirestore(title, description, reporterUid, reporterName)
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Failed to fetch reporter name: $e")
                // If name fetch fails, use the default name and proceed
                val defaultName = "Technician (${reporterUid.substring(0, 4)}...)"
                saveReportToFirestore(title, description, reporterUid, defaultName)
            }
    }

    private fun saveReportToFirestore(title: String, description: String, uid: String, name: String) {

        // 🌟 CRITICAL FIX: Generate the ID first and use it in the data model 🌟
        // This ensures reportId is never null or blank, resolving the "View Details" crash.
        val newReportRef = db.collection("reports").document()
        val newReportId = newReportRef.id

        val report = ReportModel(
            reportId = newReportId,
            jobId = PLACEHOLDER_JOB_ID, // Guaranteed to be "N/A"
            title = title,
            summary = description,
            technicianUid = uid,
            technicianName = name,
            reportType = "Issue",
            status = "New"
            // Timestamp is handled by @ServerTimestamp in ReportModel
        )

        // 3. Save the document using the reference (newReportRef.set) instead of .add
        newReportRef.set(report)
            .addOnSuccessListener {
                Toast.makeText(this, "Issue reported successfully! ID: $newReportId", Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Failed to submit report: ${e.message}")
                Toast.makeText(this, "Failed to submit report: ${e.message}", Toast.LENGTH_LONG).show()
            }
            .addOnCompleteListener {
                // Re-enable the button regardless of success/failure
                submitButton.isEnabled = true
                submitButton.text = "Submit Issue Report"
            }
    }

    companion object {
        const val LOG_TAG = "ReportIssueActivity"
    }
}