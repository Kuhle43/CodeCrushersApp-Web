package com.example.vendavalleyengineering

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.util.*

class JobAdapter(
    private val jobList: List<JobModel>,
    private val clickListener: (JobModel) -> Unit
) : RecyclerView.Adapter<JobAdapter.JobViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.service_status_item, parent, false) // Using service_status_item.xml
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = jobList[position]

        // 1. Bind Data (using IDs from your XML)
        holder.jobTypeTextView.text = job.service_type ?: "Service Details Missing"
        holder.jobStatusTextView.text = job.status?.uppercase(Locale.ROOT) ?: "PENDING"
        holder.jobDateTextView.text = "Requested: ${job.booking_date ?: "N/A"}"
        holder.jobLocationTextView.text = "Location: ${job.location_address ?: "Address Missing"}"

        // 2. Technician Logic
        val techName = job.assigned_technician_name
        val context = holder.itemView.context

        if (techName.isNullOrEmpty()) {
            holder.techNameTextView.text = "Tech: Awaiting Assignment"
            holder.messageTechButton.isEnabled = false
            holder.messageTechButton.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.gray_light))
        } else {
            holder.techNameTextView.text = "Tech: $techName"
            holder.messageTechButton.isEnabled = true
            holder.messageTechButton.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.green_success))
        }

        // 3. Status Color Logic
        val statusColor = when (job.status?.lowercase(Locale.ROOT)) {
            "completed" -> R.color.green_success
            "in progress" -> R.color.blue_primary
            "cancelled" -> R.color.red_error
            else -> R.color.gray_light
        }

        holder.jobStatusTextView.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, statusColor))

        // 4. Click Listener
        holder.messageTechButton.setOnClickListener {
            clickListener(job)
        }
    }

    override fun getItemCount(): Int = jobList.size

    inner class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Mapped IDs from service_status_item.xml
        val jobTypeTextView: TextView = itemView.findViewById(R.id.text_job_type)
        val jobStatusTextView: TextView = itemView.findViewById(R.id.text_job_status)
        val jobDateTextView: TextView = itemView.findViewById(R.id.text_job_date)
        val jobLocationTextView: TextView = itemView.findViewById(R.id.text_job_location)
        val techNameTextView: TextView = itemView.findViewById(R.id.text_tech_name)
        val messageTechButton: Button = itemView.findViewById(R.id.button_message_tech)
    }
}