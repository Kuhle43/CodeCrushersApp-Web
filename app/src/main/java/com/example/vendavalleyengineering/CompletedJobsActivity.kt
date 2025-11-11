package com.example.vendavalleyengineering

import android.os.Bundle
import android.util.Log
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

class CompletedJobsActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var jobAdapter: TechnicianJobAdapter
    private lateinit var statusMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Assuming R.layout.activity_assigned_jobs is a generic list view layout
        setContentView(R.layout.activity_assigned_jobs)

        auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        recyclerView = findViewById(R.id.recycler_view_jobs)
        statusMessage = findViewById(R.id.text_view_status_message)
        val backButton: Button = findViewById(R.id.button_back)

        // 🌟 SUGGESTION: Set the correct title if your layout has a title TextView
        // val titleTextView: TextView? = findViewById(R.id.text_view_jobs_title)
        // titleTextView?.text = "Completed Jobs"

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

        // A. Build the Firestore Query: Assigned to UID AND status IS "Completed"
        val query = db.collection("jobs")
            .whereEqualTo("assigned_technician_uid", technicianUid)
            .whereEqualTo("status", "Completed")

            // 🌟 IMPROVEMENT: Order by 'timestamp' or 'completed_at' descending
            // If you don't have 'completed_at', 'scheduled_date' DESCENDING is the next best thing
            // Assuming 'timestamp' exists and is set on creation/update:
            .orderBy("timestamp", Query.Direction.DESCENDING)
        // If the above fails, uncomment the original line:
        // .orderBy("scheduled_date", Query.Direction.DESCENDING)


        val options = FirestoreRecyclerOptions.Builder<JobModel>()
            .setQuery(query, JobModel::class.java)
            .build()

        jobAdapter = TechnicianJobAdapter(options, this)

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@CompletedJobsActivity)
            adapter = jobAdapter
        }

        // B. Check for initial empty state
        query.get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                statusMessage.text = "You have not completed any jobs yet."
                statusMessage.visibility = TextView.VISIBLE
            } else {
                statusMessage.visibility = TextView.GONE
            }
        }.addOnFailureListener { e ->
            Log.e("CompletedJobsActivity", "Error setting up adapter: ${e.message}")
            statusMessage.text = "Error loading completed jobs. Check Firestore logs."
            statusMessage.visibility = TextView.VISIBLE
            Toast.makeText(this, "Failed to load jobs.", Toast.LENGTH_SHORT).show()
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