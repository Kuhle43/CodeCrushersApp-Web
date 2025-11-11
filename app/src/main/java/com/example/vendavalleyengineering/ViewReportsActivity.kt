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
// You may not need the following if using default AppCompatActivity layout:
// import androidx.activity.enableEdgeToEdge
// import androidx.core.view.ViewCompat
// import androidx.core.view.WindowInsetsCompat

// NOTE: Ensure ReportModel.kt and ReportAdapter.kt are defined.

class ViewReportsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var reportAdapter: AdminReportAdapter
    private val reportList = mutableListOf<ReportModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // enableEdgeToEdge() // Uncomment if using modern Android X boilerplate
        setContentView(R.layout.activity_view_reports)

        // 1. Initialize RecyclerView and Adapter
        // The ID reports_recycler_view must be in your activity_view_reports.xml
        recyclerView = findViewById(R.id.reports_recycler_view)
        reportAdapter = AdminReportAdapter(reportList, this) // Pass list and context
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = reportAdapter

        // 2. Setup Back Button Navigation
        // The ID button_back_to_dashboard must be in your activity_view_reports.xml
        val backButton: Button = findViewById(R.id.button_back_to_dashboard)

        backButton.setOnClickListener {
            // Navigate back to the AdminDashboardActivity
            val intent = Intent(this, AdminDashboardActivity::class.java)
            startActivity(intent)
            finish() // Close the current activity
        }

        // 3. Fetch Data
        fetchAllReports()
    }

    private fun fetchAllReports() {
        // Clear old data before fetching new data
        reportList.clear()

        // Firestore query: Retrieve ALL reports, ordered by timestamp descending (newest first)
        db.collection("reports")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(this, "No technical reports found.", Toast.LENGTH_SHORT).show()
                    reportAdapter.notifyDataSetChanged()
                    return@addOnSuccessListener
                }

                for (document in result) {
                    // Map the document to the ReportModel data class
                    val report = document.toObject(ReportModel::class.java)
                    reportList.add(report)
                }
                reportAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                // This toast will appear if the Admin's token is invalid or Firestore rules deny access
                Toast.makeText(this, "Error loading reports. Check connection/rules: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}