package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import java.text.SimpleDateFormat
import java.util.Locale

class JobHistoryAdapter(
    options: FirestoreRecyclerOptions<JobModel>,
    // Lambda function to handle clicks: accepts the jobId (String) of the clicked item
    private val onItemClick: (String) -> Unit
) : FirestoreRecyclerAdapter<JobModel, JobHistoryAdapter.JobViewHolder>(options) {

    private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    inner class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val jobIdText: TextView = itemView.findViewById(R.id.job_item_id)
        val serviceTypeText: TextView = itemView.findViewById(R.id.job_item_service_type)
        val statusText: TextView = itemView.findViewById(R.id.job_item_status)
        val dateText: TextView = itemView.findViewById(R.id.job_item_date)

        fun bind(model: JobModel, documentId: String) {
            jobIdText.text = "#$documentId"
            serviceTypeText.text = model.service_type
            statusText.text = model.status


            // Connects the entire item view to the click lambda
            itemView.setOnClickListener {
                onItemClick(documentId)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_job_history, parent, false) // ⬅️ Requires XML layout: item_job_history.xml
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int, model: JobModel) {
        // Retrieve the document ID (jobId) at this position
        val jobId = snapshots.getSnapshot(position).id
        holder.bind(model, jobId)
    }
}