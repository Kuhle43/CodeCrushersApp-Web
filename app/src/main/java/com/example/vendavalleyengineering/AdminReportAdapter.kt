package com.example.vendavalleyengineering

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale
import android.widget.Toast


class AdminReportAdapter(
    private val reports: List<ReportModel>,
    private val context: Context
) : RecyclerView.Adapter<AdminReportAdapter.ReportViewHolder>() {

    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // IDs match item_report.xml
        val reportId: TextView = itemView.findViewById(R.id.text_report_id)
        val reportTitle: TextView = itemView.findViewById(R.id.text_report_title)
        val reporterInfo: TextView = itemView.findViewById(R.id.text_reporter_info)
        val reportStatus: TextView = itemView.findViewById(R.id.text_report_status)

        // NEWLY ADDED: Submitted Date TextView
        val submittedDate: TextView = itemView.findViewById(R.id.submitted_date)

        // NEWLY ADDED: Details Button
        val detailsButton: Button = itemView.findViewById(R.id.report_details_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]
        // Ensure status is handled safely, assuming it might be null
        val currentStatus = report.status ?: "N/A"
        val reportType = report.reportType ?: "Report" // Define reportType safely

        // ---------------------------------------------------------------------
        // 🌟 FIX: Improve Report Title Display for Issue Reports 🌟
        // ---------------------------------------------------------------------
        val reportMainTitle: String

        if (reportType.equals("Issue", ignoreCase = true)) {
            // If it's an Issue, display the actual title/topic from the submission
            // Example: "Issue: Login screen is slow"
            reportMainTitle = "Issue: ${report.title ?: "General Problem"}"
        } else {
            // For other reports (e.g., Job Completion), stick to Type (Job ID) format
            // Example: "Job Completion (Job: 12345)"
            val jobIdText = report.jobId?.take(5) ?: "N/A"
            reportMainTitle = "$reportType (Job: $jobIdText)"
        }
        // ---------------------------------------------------------------------

        // Set the Text Views
        holder.reportId.text = "Report ID: #${report.reportId?.take(6)?.toUpperCase(Locale.getDefault()) ?: "N/A"}"
        holder.reportTitle.text = reportMainTitle // Use the dynamically created title

        // Use reporterInfo for technician name only
        holder.reporterInfo.text = "Reported by: ${report.technicianName ?: "Unknown"}"

        // Using java.util.Date directly (Fix for ClassCastException)
        holder.submittedDate.text = "Submitted: " + (report.timestamp?.let {
            dateFormatter.format(it)
        } ?: "N/A")

        holder.reportStatus.text = "Status: $currentStatus"

        // Set status color (for Admin review)
        val colorRes = when (currentStatus.toLowerCase(Locale.getDefault())) {
            "submitted", "pending review" -> android.R.color.holo_orange_dark
            "pending approval" -> android.R.color.holo_blue_dark
            "reviewed", "approved" -> android.R.color.holo_green_dark
            else -> android.R.color.black
        }
        holder.reportStatus.setTextColor(ContextCompat.getColor(context, colorRes))

        // ---------------------------------------------------------------------
        // 🌟 FINAL FIX: Use isNullOrBlank() check before launching Intent 🌟
        // ---------------------------------------------------------------------
        holder.detailsButton.setOnClickListener {
            val id = report.reportId
            if (!id.isNullOrBlank()) { // Ensures ID is not null, empty, or whitespace
                val intent = Intent(context, ReportDetailActivity::class.java).apply {
                    putExtra("REPORT_ID", id)
                }
                context.startActivity(intent)
            } else {
                // This Toast handles cases where the ID is missing (like the "#" reports)
                Toast.makeText(context, "Cannot view details: Report ID is invalid or missing.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount() = reports.size
}