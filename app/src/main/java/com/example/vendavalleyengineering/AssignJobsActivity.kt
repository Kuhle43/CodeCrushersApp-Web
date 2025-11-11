package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.FieldValue // Required for timestamp update

// NOTE: Assumes AdminJobAdapter, JobModel, and TechnicianModel are defined.

class AssignJobsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var unassignedJobAdapter: AdminJobAdapter
    private val unassignedJobList = mutableListOf<JobModel>()

    // This list will hold available technicians for the assignment process
    val availableTechnicians = mutableListOf<TechnicianModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assign_jobs)

        // 🌟 1. DEFINE THE handleDetailsClick LAMBDA (The Fix) 🌟
        val handleDetailsClick: (JobModel) -> Unit = { clickedJob ->
            if (clickedJob.jobId.isNotEmpty()) {
                val intent = Intent(this, JobDetailActivity::class.java).apply {
                    putExtra("JOB_ID", clickedJob.jobId)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Error: Job ID not provided.", Toast.LENGTH_SHORT).show()
            }
        }
        // ----------------------------------------------------

        // 2. Initialize RecyclerView
        recyclerView = findViewById(R.id.unassigned_jobs_recycler_view)

        // 3. Initialize AdminJobAdapter with ALL REQUIRED ARGUMENTS
        unassignedJobAdapter = AdminJobAdapter(
            jobsList = unassignedJobList,
            context = this,
            availableTechnicians = availableTechnicians,
            onAssignJob = ::assignJobToTechnician,
            onDetailsClick = handleDetailsClick // ⬅️ NOW PASSES THE DEFINED LAMBDA
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = unassignedJobAdapter

        // 4. Setup Back Button Navigation
        val backButton: Button = findViewById(R.id.button_back_to_dashboard)
        backButton.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            startActivity(intent)
            finish()
        }

        // 5. Fetch Data
        fetchUnassignedJobs()
        fetchAvailableTechnicians()
    }

    private fun fetchUnassignedJobs() {
        unassignedJobList.clear()

        db.collection("jobs")
            .whereEqualTo("status", "Pending")
            .orderBy("booking_date", Query.Direction.ASCENDING)
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(this, "No new jobs needing assignment.", Toast.LENGTH_SHORT).show()
                    unassignedJobAdapter.notifyDataSetChanged()
                    return@addOnSuccessListener
                }

                for (document in result) {
                    val job = document.toObject(JobModel::class.java)
                    job.jobId = document.id
                    unassignedJobList.add(job)
                }
                unassignedJobAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading unassigned jobs: ${e.message}", Toast.LENGTH_LONG).show()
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
                unassignedJobAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load technician list: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    /**
     * CORE FUNCTION: Updates the job document with the assigned technician's UID and Name.
     */
    fun assignJobToTechnician(jobId: String, technicianUid: String, technicianName: String) {
        val jobRef = db.collection("jobs").document(jobId)

        // Data to update in the Job document
        val updateData = hashMapOf(
            "status" to "Assigned",
            "assigned_technician_uid" to technicianUid,
            "assigned_technician_name" to technicianName,
            "assignment_timestamp" to FieldValue.serverTimestamp()
        )

        jobRef.update(updateData as Map<String, Any>)
            .addOnSuccessListener {
                Toast.makeText(this, "Job $jobId assigned to $technicianName.", Toast.LENGTH_LONG).show()
                // Refresh the list after successful assignment
                fetchUnassignedJobs()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Assignment failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}