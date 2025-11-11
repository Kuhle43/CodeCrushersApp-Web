package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log

class AllBookingsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var AdminJobAdapter: AdminJobAdapter // Note: Using the AdminJobAdapter name
    private val jobList = mutableListOf<JobModel>()

    // 1. DECLARE REQUIRED MISSING VARIABLES for the AdminJobAdapter constructor
    private val dummyTechnicians = mutableListOf<TechnicianModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_bookings)

        // 2. Initialize RecyclerView
        recyclerView = findViewById(R.id.all_bookings_recycler_view)

        // --- DEFINE LAMBDA HANDLERS ---

        // A. Define the dummy assignment function (already present)
        val dummyAssignmentFunction: (String, String, String) -> Unit = { jobId, techUid, techName ->
            Toast.makeText(this, "Assignment functionality disabled here.", Toast.LENGTH_SHORT).show()
        }

        // 🌟 B. CRITICAL FIX: Define the onDetailsClick lambda 🌟
        val handleDetailsClick: (JobModel) -> Unit = { clickedJob ->
            if (clickedJob.jobId.isNotEmpty()) {
                val intent = Intent(this, JobDetailActivity::class.java).apply {
                    // Pass the unique Job ID to the detail activity
                    putExtra("JOB_ID", clickedJob.jobId)
                }
                startActivity(intent)
            } else {
                // This is the source of the "Job ID not provided" message
                Toast.makeText(this, "Error: Job ID not provided.", Toast.LENGTH_SHORT).show()
            }
        }
        // --- END LAMBDA DEFINITION ---

        // 4. Initialize AdminJobAdapter with ALL FIVE REQUIRED ARGUMENTS
        // Assuming AdminJobAdapter constructor is: (List<JobModel>, Context, List<TechnicianModel>, (String, String, String)->Unit, (JobModel)->Unit)
        AdminJobAdapter = AdminJobAdapter(
            jobList,
            this,
            dummyTechnicians,
            dummyAssignmentFunction,
            handleDetailsClick // ⬅️ PASS THE NEW DETAILS HANDLER
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = AdminJobAdapter

        // 5. Initialize and set up the Back Button
        val backButton: Button = findViewById(R.id.button_back_to_dashboard)
        backButton.setOnClickListener {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            startActivity(intent)
            finish()
        }

        // 6. Fetch Data
        fetchAllJobs()
    }

    override fun onResume() {
        super.onResume()
        // Ensure data is reloaded when returning from other activities (like JobDetailActivity)
        if (jobList.isNotEmpty()) {
            jobList.clear()
        }
        fetchAllJobs()
    }

    private fun fetchAllJobs() {
        // Clear list to handle initial load or reload onResume
        if (jobList.isNotEmpty()) {
            jobList.clear()
        }

        db.collection("jobs")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(this, "No jobs found in the system.", Toast.LENGTH_SHORT).show()
                    AdminJobAdapter.notifyDataSetChanged()
                    return@addOnSuccessListener
                }

                for (document in result) {
                    try {
                        val job = document.toObject(JobModel::class.java)
                        // CRITICAL: Ensure the Job ID (Document ID) is correctly stored in the model
                        job.jobId = document.id
                        jobList.add(job)
                    } catch (e: Exception) {
                        Log.e("AllBookingsActivity", "Error mapping document ${document.id}: ${e.message}")
                    }
                }
                AdminJobAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading bookings: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}