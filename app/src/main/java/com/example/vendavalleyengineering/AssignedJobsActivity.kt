package com.example.vendavalleyengineering

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AssignedJobsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var jobAdapter: TechnicianJobAdapter
    private lateinit var statusMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigned_jobs)

        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        recyclerView = findViewById(R.id.recycler_view_jobs)
        statusMessage = findViewById(R.id.text_view_status_message)
        val backButton: Button = findViewById(R.id.button_back)

        backButton.setOnClickListener {
            finish()
        }

        if (currentUser == null) {
            Toast.makeText(this, "Authentication error. Please log in.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // --- Setup Firestore Adapter ---
        setupAdapter(currentUser.uid)
    }

    private fun setupAdapter(technicianUid: String) {

        // 🌟 FIX: Use whereIn for status to avoid complex index requirements 🌟
        // We only want jobs that are NOT completed.
        val activeStatuses = listOf("Assigned", "In Progress", "Pending", "On Hold")

        // A. Build the Firestore Query: Assigned to UID AND status is NOT "Completed"
        val query = db.collection("jobs")
            // 1. Filter by the currently logged-in technician's UID
            .whereEqualTo("assigned_technician_uid", technicianUid)
            // 2. Filter by active statuses
            .whereIn("status", activeStatuses)
            // 3. Order by status (Assigned first, then In Progress) and then date
            .orderBy("status", Query.Direction.ASCENDING)
            .orderBy("scheduled_date", Query.Direction.ASCENDING)

        val options = FirestoreRecyclerOptions.Builder<JobModel>()
            .setQuery(query, JobModel::class.java)
            .build()

        jobAdapter = TechnicianJobAdapter(options, this)

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@AssignedJobsActivity)
            adapter = jobAdapter
        }

        // B. Check for initial empty state
        query.get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                statusMessage.text = "You have no currently assigned jobs."
                statusMessage.visibility = TextView.VISIBLE
            } else {
                statusMessage.visibility = TextView.GONE
            }
        }
    }

    override fun onStart() {
        super.onStart()
        jobAdapter.startListening()
    }

    override fun onStop() {
        super.onStop()
        jobAdapter.stopListening()
    }
}