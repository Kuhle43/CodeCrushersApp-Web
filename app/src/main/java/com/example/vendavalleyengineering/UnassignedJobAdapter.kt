package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.DocumentId

// It's better practice to use List<Job> instead of ArrayList<Job>
// if the list isn't being modified within the adapter.
class UnassignedJobAdapter(private val jobList: List<Job>) :
    RecyclerView.Adapter<UnassignedJobAdapter.JobViewHolder>() {

    // 1. ViewHolder Class
    inner class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val jobId: TextView = itemView.findViewById(R.id.text_job_id)
        val jobTitle: TextView = itemView.findViewById(R.id.text_job_title)
        val jobLocation: TextView = itemView.findViewById(R.id.text_job_location)
        val jobDescription: TextView = itemView.findViewById(R.id.text_job_description)
        val assignButton: Button = itemView.findViewById(R.id.button_assign)
    }

    // 2. onCreateViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_job_assignable, parent, false)
        return JobViewHolder(view)
    }

    // 3. onBindViewHolder: Binds the data to the views
    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val currentJob = jobList[position]

        // 🚨 FIX: Use 'service_type' for the title/job name
        holder.jobTitle.text = currentJob.service_type ?: "Service Type N/A"

        // 🚨 FIX: Use 'location_address' for the location
        holder.jobLocation.text = "Location: ${currentJob.location_address ?: "N/A"}"

        // Use 'id' for the Job ID
        holder.jobId.text = currentJob.id?.let { "Job ID: #${it.substring(0, 8)}" } ?: "Job ID: N/A"

        // Use 'description' for the details
        holder.jobDescription.text = currentJob.description?.take(70) ?: "No description provided"


        // Setup click listener for the Assign Button
        holder.assignButton.setOnClickListener {
            // TODO: Implement navigation or dialog to select and assign a technician
            Toast.makeText(holder.itemView.context,
                "Ready to assign job: ${currentJob.service_type}",
                Toast.LENGTH_SHORT).show()
        }

        // Optional: Set up a click listener for the entire card for details
        holder.itemView.setOnClickListener {
            Toast.makeText(holder.itemView.context,
                "Viewing details for job ${currentJob.id}",
                Toast.LENGTH_SHORT).show()
        }
    }

    // 4. getItemCount
    override fun getItemCount() = jobList.size
}