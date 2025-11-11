package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.Timestamp // Import the Firebase Timestamp class
import java.text.SimpleDateFormat
import java.util.Locale

class MessageAdapter(
    options: FirestoreRecyclerOptions<MessageModel>,
    private val currentUserId: String
) : FirestoreRecyclerAdapter<MessageModel, MessageAdapter.MessageViewHolder>(options) {

    // Define constants for view types
    companion object {
        private const val VIEW_TYPE_SENDER = 1 // Message sent by the current user
        private const val VIEW_TYPE_RECEIVER = 2 // Message received from the other user
    }

    // Use a standard format for time display
    private val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())

    // ------------------------------------
    // --- ViewHolder Class ---
    // ------------------------------------
    inner class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // ID: R.id.text_message_content used for message text
        val messageText: TextView = itemView.findViewById(R.id.text_message_content)
        // ID: R.id.text_message_time used for timestamp
        val timeText: TextView = itemView.findViewById(R.id.text_message_time)
    }

    // ------------------------------------
    // --- Determine View Type ---
    // ------------------------------------
    override fun getItemViewType(position: Int): Int {
        val message = getItem(position)
        // CRUCIAL: Check if the message sender matches the current logged-in user
        return if (message.senderId == currentUserId) {
            VIEW_TYPE_SENDER
        } else {
            VIEW_TYPE_RECEIVER
        }
    }

    // ------------------------------------
    // --- Create ViewHolder based on View Type ---
    // ------------------------------------
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layoutId = when (viewType) {
            // NOTE: Ensure these layout IDs (item_message_sent/received) match your XML file names
            VIEW_TYPE_SENDER -> R.layout.item_message_sent
            VIEW_TYPE_RECEIVER -> R.layout.item_message_received
            else -> throw IllegalArgumentException("Invalid view type: $viewType")
        }
        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return MessageViewHolder(view)
    }

    // ------------------------------------
    // --- Bind Data (FIXED CONTENT & TIMESTAMP) ---
    // ------------------------------------
    override fun onBindViewHolder(holder: MessageViewHolder, position: Int, model: MessageModel) {

        // FIX 1: Use 'model.content' to match the MessageModel field name
        holder.messageText.text = model.content

        // FIX 2: Safely handle the timestamp which can be a Date (if read directly) or a Firebase Timestamp (if the model is defined as Any?)
        val date: java.util.Date? = when (val timestamp = model.timestamp) {
            is Timestamp -> timestamp.toDate()
            is java.util.Date -> timestamp
            else -> null
        }

        holder.timeText.text = date?.let {
            timeFormatter.format(it)
        } ?: ""
    }
}