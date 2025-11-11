package com.example.vendavalleyengineering

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class AdminJobAdapter(
    private val jobsList: MutableList<JobModel>,
    private val context: Context,
    private val availableTechnicians: MutableList<TechnicianModel>,
    private val onAssignJob: (String, String, String) -> Unit,
    // 🌟 1. Store the lambda as a private property
    private val onDetailsClick: (JobModel) -> Unit
) : RecyclerView.Adapter<AdminJobAdapter.JobViewHolder>() {

    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    companion object {
        const val EXTRA_JOB_ID = "com.example.vendavalleyengineering.JOB_ID"
    }

    inner class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val jobId: TextView = itemView.findViewById(R.id.job_id_text)
        val serviceType: TextView = itemView.findViewById(R.id.job_service_type)
        val customerName: TextView = itemView.findViewById(R.id.job_customer_name)
        val scheduledDate: TextView = itemView.findViewById(R.id.job_scheduled_date)
        val status: TextView = itemView.findViewById(R.id.job_status)
        val technicianName: TextView = itemView.findViewById(R.id.job_technician_name)
        val detailsButton: Button = itemView.findViewById(R.id.job_details_button)
        val assignButton: Button = itemView.findViewById(R.id.button_assign)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_job_assignment, parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = jobsList[position]
        val currentStatus = job.status ?: "Pending"

        // 1. DISPLAY JOB DETAILS
        holder.jobId.text = "Job ID: #${job.jobId.take(6).toUpperCase(Locale.ROOT)}"
        holder.serviceType.text = job.service_type ?: "N/A"
        holder.customerName.text = "Customer: ${job.customer_name ?: "N/A"}"



        holder.status.text = "Status: $currentStatus"
        holder.technicianName.text = "Assigned: ${job.assigned_technician_name ?: "None"}"

        // Set status color
        val colorRes = when (currentStatus.toLowerCase(Locale.ROOT)) {
            "pending" -> android.R.color.holo_orange_dark
            "assigned", "in progress" -> android.R.color.holo_blue_dark
            "completed" -> android.R.color.holo_green_dark
            else -> android.R.color.black
        }
        holder.status.setTextColor(ContextCompat.getColor(context, colorRes))

        // 🌟 2. DETAILS BUTTON FIX: Use the lambda to delegate the click back to the Activity 🌟
        holder.detailsButton.setOnClickListener {
            onDetailsClick(job) // Call the lambda, passing the full JobModel
        }
        // Removed the hardcoded Intent logic that was causing the issue,
        // as the Activity now handles passing the ID via Intent.

        // 3. ASSIGN BUTTON (CRITICAL PART)
        if (currentStatus == "Pending") {
            holder.assignButton.visibility = View.VISIBLE
            holder.assignButton.setOnClickListener {
                showTechnicianSelectionDialog(job)
            }
        } else {
            holder.assignButton.visibility = View.GONE
        }
    }

    private fun showTechnicianSelectionDialog(job: JobModel) {
        if (availableTechnicians.isEmpty()) {
            Toast.makeText(context, "No technicians available to assign.", Toast.LENGTH_SHORT).show()
            return
        }

        val technicianNames = availableTechnicians.map { it.name }.toTypedArray()

        AlertDialog.Builder(context)
            .setTitle("Assign Job #${job.jobId.take(6).toUpperCase(Locale.ROOT)}")
            .setSingleChoiceItems(technicianNames, -1) { dialog, which ->
                val selectedTechnician = availableTechnicians[which]

                AlertDialog.Builder(context)
                    .setTitle("Confirm Assignment")
                    .setMessage("Assign ${job.service_type} to ${selectedTechnician.name}?")
                    .setPositiveButton("Confirm") { confirmDialog, _ ->
                        onAssignJob(job.jobId, selectedTechnician.uid, selectedTechnician.name)
                        confirmDialog.dismiss()
                        dialog.dismiss()
                    }
                    .setNegativeButton("Cancel") { confirmDialog, _ ->
                        confirmDialog.dismiss()
                    }
                    .show()
            }
            .setNegativeButton("Close") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun getItemCount() = jobsList.size
}