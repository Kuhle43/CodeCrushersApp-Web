package com.example.vendavalleyengineering

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions


class TechnicianAdapter(
    // It uses the UserModel to represent a technician
    options: FirestoreRecyclerOptions<UserModel>,
    // The listener executes when a technician is selected
    private val listener: (technicianUid: String, technicianName: String) -> Unit // Selection listener
) : FirestoreRecyclerAdapter<UserModel, TechnicianAdapter.TechViewHolder>(options) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TechViewHolder {
        // This inflates the layout for a single technician selection item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_technician_selection, parent, false)
        return TechViewHolder(view)
    }

    override fun onBindViewHolder(holder: TechViewHolder, position: Int, model: UserModel) {
        holder.nameTextView.text = model.name
        holder.emailTextView.text = model.email

        // --- Availability Status Logic (Using the field from your UserModel) ---
        val status = model.availability_status
        holder.statusTextView.text = "Status: $status"

        // Color-code the status for quick visibility
        val statusColor = when (status.toLowerCase()) {
            "available" -> Color.parseColor("#4CAF50") // Green
            "on job" -> Color.parseColor("#FF9800") // Orange
            "off duty" -> Color.parseColor("#F44336") // Red
            else -> Color.GRAY
        }
        holder.statusTextView.setTextColor(statusColor)

        // Set the click listener to select this technician
        holder.itemView.setOnClickListener {
            // Pass the technician's UID and Name back to the AssignJobActivity
            listener.invoke(model.uid, model.name)
        }
    }

    // --- ViewHolder Class ---
    class TechViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // These IDs must match the item_technician_selection.xml layout
        val nameTextView: TextView = itemView.findViewById(R.id.text_tech_name)
        val emailTextView: TextView = itemView.findViewById(R.id.text_tech_email)
        // NOTE: This TextView is now un-commented and required in the XML
        val statusTextView: TextView = itemView.findViewById(R.id.text_tech_status)
    }
}