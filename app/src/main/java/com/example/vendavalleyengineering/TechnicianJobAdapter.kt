package com.example.vendavalleyengineering

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

// NOTE: Class name MUST be TechnicianJobAdapter
class TechnicianJobAdapter(
    options: FirestoreRecyclerOptions<JobModel>,
    private val context: Context
) : FirestoreRecyclerAdapter<JobModel, TechnicianJobAdapter.JobViewHolder>(options) {

    private val db = FirebaseFirestore.getInstance()
    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    inner class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // NOTE: These IDs must match your item_technician_job.xml layout
        val jobIdText: TextView = itemView.findViewById(R.id.text_job_id)
        val jobTitleText: TextView = itemView.findViewById(R.id.text_job_title)
        val jobLocationText: TextView = itemView.findViewById(R.id.text_job_location)
        val jobStatusText: TextView = itemView.findViewById(R.id.text_job_status)
        val jobDescriptionText: TextView = itemView.findViewById(R.id.text_job_description)
        val actionButton: Button = itemView.findViewById(R.id.button_job_action)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_technician_selection , parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int, model: JobModel) {
        // Bind data
        holder.jobIdText.text = "Job ID: ${model.jobId}"
        holder.jobTitleText.text = model.service_type ?: "Service Request"
        holder.jobLocationText.text = "Location: ${model.location_address ?: "N/A"}"
        holder.jobDescriptionText.text = model.description ?: "No description provided."
        holder.jobStatusText.text = "Status: ${model.status ?: "Pending"}"

        // Handle Action Button Visibility and Logic
        setupActionButton(holder.actionButton, model)

        // Click listener for the entire card (opens detail screen)
        holder.itemView.setOnClickListener {
            val intent = Intent(context, JobDetailActivity::class.java).apply {
                putExtra("JOB_ID", model.jobId)
            }
            context.startActivity(intent)
        }
    }

    private fun setupActionButton(button: Button, model: JobModel) {
        when (model.status?.toLowerCase()) {
            "assigned", "pending" -> {
                button.text = "Start Job"
                button.visibility = View.VISIBLE
                button.setOnClickListener {
                    updateJobStatus(model.jobId, "In Progress")
                }
            }
            "in progress" -> {
                button.text = "Complete"
                button.visibility = View.VISIBLE
                button.setOnClickListener {
                    // Navigate to the Job Detail screen so the JobDetailActivity can handle completion and report prompt
                    val intent = Intent(context, JobDetailActivity::class.java).apply {
                        putExtra("JOB_ID", model.jobId)
                    }
                    context.startActivity(intent)
                }
            }
            else -> {
                // Completed, Reviewed, etc.
                button.visibility = View.GONE
            }
        }
    }

    private fun updateJobStatus(jobId: String?, newStatus: String) {
        if (jobId == null) return

        db.collection("jobs").document(jobId)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(context, "Job marked as $newStatus.", Toast.LENGTH_SHORT).show()
                // The FirestoreRecyclerAdapter automatically handles list refresh.
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Failed to update status: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}