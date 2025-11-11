package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.firebase.ui.firestore.FirestoreRecyclerOptions

class JobHistoryActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var jobHistoryAdapter: JobHistoryAdapter

    // Companion object for Intent Extra key
    companion object {
        const val EXTRA_JOB_ID = "JOB_ID"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_job_history) // XML layout to be created next

        auth = FirebaseAuth.getInstance()
        recyclerView = findViewById(R.id.job_history_recycler_view)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 1. Check if user is logged in
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Please log in to view job history.", Toast.LENGTH_LONG).show()
            // Optionally redirect to LoginActivity
            finish()
            return
        }

        // 2. Setup Back Button (Assuming navigation from a Customer Dashboard)
        val backButton: Button = findViewById(R.id.button_back_to_dashboard)
        backButton.setOnClickListener { finish() }


        // 3. Setup Firestore Adapter
        setupAdapter(user.uid)
        recyclerView.adapter = jobHistoryAdapter
    }

    private fun setupAdapter(customerUid: String) {
        // A. Build the Query: Fetch all jobs for the current user, ordered by schedule date
        val query = db.collection("jobs")
            .whereEqualTo("customer_uid", customerUid)
            .orderBy("scheduled_date", Query.Direction.DESCENDING)

        // B. Build the FirestoreRecyclerOptions
        val options = FirestoreRecyclerOptions.Builder<JobModel>()
            .setQuery(query, JobModel::class.java)
            .build()

        // C. Instantiate the Adapter with the click listener
        jobHistoryAdapter = JobHistoryAdapter(options) { jobId ->
            // Handle job item click: Launch the job detail screen
            val intent = Intent(this, JobDetailActivity::class.java).apply {
                putExtra(EXTRA_JOB_ID, jobId)
            }
            startActivity(intent)
        }
    }

    // --- CRITICAL Lifecycle Management for FirestoreRecyclerAdapter ---

    override fun onStart() {
        super.onStart()
        jobHistoryAdapter.startListening()
    }

    override fun onStop() {
        super.onStop()
        jobHistoryAdapter.stopListening()
    }
}