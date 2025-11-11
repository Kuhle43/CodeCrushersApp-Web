package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * Adapter for displaying a list of users in the Admin's User Management screen.
 * It uses lambda callbacks to notify the Activity when 'Edit Role' or 'Toggle Status' is clicked.
 */
class UserAdapter(
    // Uses the full UserModel which contains the uid and is_active fields
    private val userList: ArrayList<UserModel>,
    private val onEditRole: (UserModel) -> Unit,        // Callback for Edit Role button click
    private val onToggleStatus: (UserModel) -> Unit    // Callback for Toggle Status button click
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userName: TextView = itemView.findViewById(R.id.text_user_name)
        val userEmail: TextView = itemView.findViewById(R.id.text_user_email)
        val userRole: TextView = itemView.findViewById(R.id.text_user_role)
        val editRoleButton: Button = itemView.findViewById(R.id.button_edit_user)
        val toggleStatusButton: Button = itemView.findViewById(R.id.button_toggle_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val currentUser = userList[position]

        // Data binding
        holder.userName.text = "Name: ${currentUser.name}"
        holder.userEmail.text = "Email: ${currentUser.email}"
        holder.userRole.text = "Role: ${currentUser.role}"

        // Set status button text and color based on user status
        // Checks the is_active field from the UserModel
        if (currentUser.is_active) {
            holder.toggleStatusButton.text = "Deactivate"
            // Use a specific resource if defined in your project (e.g., R.color.vv_red)
            holder.toggleStatusButton.setBackgroundResource(android.R.color.holo_red_dark)
        } else {
            holder.toggleStatusButton.text = "Activate"
            holder.toggleStatusButton.setBackgroundResource(android.R.color.holo_green_dark)
        }

        // Click listeners pass the full UserModel back to the activity
        holder.editRoleButton.setOnClickListener {
            onEditRole(currentUser)
        }

        holder.toggleStatusButton.setOnClickListener {
            onToggleStatus(currentUser)
        }
    }

    override fun getItemCount() = userList.size
}