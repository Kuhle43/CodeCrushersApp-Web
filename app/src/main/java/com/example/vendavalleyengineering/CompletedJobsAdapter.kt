package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import androidx.core.content.ContextCompat

// Use List<Job> in the signature for better practice, which is compatible with ArrayList<Job>
class CompletedJobsAdapter(private val jobList: List<Job>) :
    RecyclerView.Adapter<CompletedJobsAdapter.JobViewHolder>() {

    inner class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val jobId: TextView = itemView.findViewById(R.id.text_job_id)
        val jobTitle: TextView = itemView.findViewById(R.id.text_job_title)
        val jobLocation: TextView = itemView.findViewById(R.id.text_job_location)
        val jobDescription: TextView = itemView.findViewById(R.id.text_job_description)
        val status: TextView = itemView.findViewById(R.id.text_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_job_completed, parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val currentJob = jobList[position]
        val context = holder.itemView.context

        // 🚨 FIX 1: Use 'service_type' for the title
        holder.jobTitle.text = currentJob.service_type ?: "Service Name N/A"

        // 🚨 FIX 2: Use 'location_address' for the location
        holder.jobLocation.text = "Location: ${currentJob.location_address ?: "N/A"}"

        // Use a truncated ID for display
        holder.jobId.text = currentJob.id?.let { "Job ID: #${it.substring(0, 8)}" } ?: "Job ID: N/A"

        // Use 'description' for the job details
        holder.jobDescription.text = "Details: ${currentJob.description?.take(70)}${if ((currentJob.description?.length ?: 0) > 70) "..." else ""}"

        // Status binding (should be "Completed" for this list)
        holder.status.text = currentJob.status?.uppercase() ?: "STATUS N/A"

        // Optional: Set a specific color for the Completed status
        holder.status.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark))


        holder.itemView.setOnClickListener {
            // Provide details about the completed job
            Toast.makeText(context,
                "Viewing completion details for ${currentJob.service_type}",
                Toast.LENGTH_SHORT).show()

            // TODO: Implement navigation to a JobDetailActivity here
        }
    }

    override fun getItemCount() = jobList.size
}