package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class IssueReportAdapter(private val reportList: ArrayList<IssueReport>) :
    RecyclerView.Adapter<IssueReportAdapter.ReportViewHolder>() {

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val reportId: TextView = itemView.findViewById(R.id.text_report_id)
        val reportTitle: TextView = itemView.findViewById(R.id.text_report_title)
        val reporterInfo: TextView = itemView.findViewById(R.id.text_reporter_info)
        val reportStatus: TextView = itemView.findViewById(R.id.text_report_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val currentReport = reportList[position]

        holder.reportId.text = "Report ID: ${currentReport.id}"
        holder.reportTitle.text = "Title: ${currentReport.title}"
        holder.reporterInfo.text = "Reported by: ${currentReport.reporterId} on ${currentReport.dateReported}"
        holder.reportStatus.text = currentReport.status

        // Set status color dynamically
        val colorResId = when (currentReport.status) {
            "New" -> android.R.color.holo_red_dark
            "Acknowledged" -> android.R.color.holo_orange_dark
            "Resolved" -> android.R.color.holo_green_dark
            else -> android.R.color.black
        }
        holder.reportStatus.setTextColor(ContextCompat.getColor(holder.itemView.context, colorResId))

        holder.itemView.setOnClickListener {
            Toast.makeText(holder.itemView.context,
                "Opening details for report ${currentReport.id}",
                Toast.LENGTH_SHORT).show()
            // Here you would launch a ReportDetailActivity
        }
    }

    override fun getItemCount() = reportList.size
}