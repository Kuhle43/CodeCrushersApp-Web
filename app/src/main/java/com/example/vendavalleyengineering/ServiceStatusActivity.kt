package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.ktx.Firebase

class ServiceStatusActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_JOB_ID = "com.example.vendavalleyengineering.JOB_ID"
        const val EXTRA_TECH_UID = "com.example.vendavalleyengineering.TECH_UID"
        const val EXTRA_TECH_NAME = "com.example.vendavalleyengineering.TECH_NAME"
    }

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: JobAdapter
    private val jobList = mutableListOf<JobModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_service_status)

        auth = Firebase.auth
        db = FirebaseFirestore.getInstance()

        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Session expired. Please log in.", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        val customerUid = currentUser.uid

        recyclerView = findViewById(R.id.service_status_recyclerview)
        val backButton: Button = findViewById(R.id.back_to_dashboard_button)

        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = JobAdapter(jobList) { clickedJob ->
            startChatActivity(clickedJob)
        }
        recyclerView.adapter = adapter

        // If you are testing, ensure a test job for this user exists in Firestore!
        loadCustomerJobs(customerUid)

        backButton.setOnClickListener {
            startActivity(Intent(this, CustomerDashboardActivity::class.java))
            finish()
        }
    }

    private fun loadCustomerJobs(customerUid: String) {
        db.collection("jobs")
            .whereEqualTo("customer_uid", customerUid)
            .orderBy("booking_date", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                jobList.clear()

                for (document in result) {
                    try {
                        // 🟢 MANUAL MAPPING: Reverting to the safe, manual method to prevent the crash
                        val job = JobModel(
                            jobId = document.id,
                            service_type = document.getString("service_type"),
                            description = document.getString("description"),
                            customer_uid = document.getString("customer_uid"),
                            customer_name = document.getString("customer_name"),
                            location_address = document.getString("location_address"),
                            customer_email = document.getString("customer_email"),
                            status = document.getString("status"),
                            assigned_technician_uid = document.getString("assigned_technician_uid"),
                            assigned_technician_name = document.getString("assigned_technician_name"),
                            booking_date = document.getString("booking_date")
                        )
                        jobList.add(job)
                    } catch (e: Exception) {
                        // This catch block prevents the app from crashing and reports the bad document.
                        Log.e("ServiceStatus", "CRITICAL MANUAL MAPPING FAILURE: Doc ID ${document.id}. Error: ${e.message}")
                        Log.e("ServiceStatus", "DOCUMENT DATA: ${document.data}")
                        Toast.makeText(this, "CRITICAL: Data issue on job ${document.id}. Check Logcat.", Toast.LENGTH_LONG).show()
                    }
                }

                adapter.notifyDataSetChanged()

                if (jobList.isEmpty()) {
                    Toast.makeText(this, "You have no active or completed bookings.", Toast.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener { e ->
                Log.e("ServiceStatus", "Error loading jobs: ${e.message}")
                // This failure is usually FAILED_PRECONDITION (missing index) or network error.
                Toast.makeText(this, "Error loading status: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun startChatActivity(job: JobModel) {
        val technicianUid = job.assigned_technician_uid
        val technicianName = job.assigned_technician_name

        if (job.status == "Pending") {
            Toast.makeText(this, "Job is Pending: Please wait for a technician to be assigned before chatting.", Toast.LENGTH_LONG).show()
            return
        }

        if (technicianUid.isNullOrEmpty() || technicianName.isNullOrEmpty()) {
            Toast.makeText(this, "Technician details are missing. Cannot start chat. (Ensure Technician is Assigned)", Toast.LENGTH_LONG).show()
            return
        }

        val intent = Intent(this, MessagingActivity::class.java).apply {
            putExtra(MessagingActivity.EXTRA_RECIPIENT_ID, technicianUid)
            putExtra(MessagingActivity.EXTRA_RECIPIENT_NAME, technicianName)
        }
        startActivity(intent)
    }
}