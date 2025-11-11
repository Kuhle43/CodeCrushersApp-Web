package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class ChatAdapter(
    private val messages: List<ChatMessageModel>,
    private val currentUserId: String
) : RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    // Constants for view types
    private val VIEW_TYPE_SENT = 1
    private val VIEW_TYPE_RECEIVED = 2

    // Date formatter for message timestamp
    private val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())

    /**
     * Base ViewHolder class to hold the views common to both sent and received messages.
     */
    abstract class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        abstract fun bind(message: ChatMessageModel, timeFormatter: SimpleDateFormat)
    }

    /**
     * ViewHolder for messages sent by the current user (aligned right).
     */
    inner class SentMessageViewHolder(itemView: View) : MessageViewHolder(itemView) {
        private val messageBody: TextView = itemView.findViewById(R.id.text_message_body)
        private val messageTime: TextView = itemView.findViewById(R.id.text_message_time)

        override fun bind(message: ChatMessageModel, timeFormatter: SimpleDateFormat) {
            messageBody.text = message.messageText

            // Format and display the timestamp
            message.timestamp?.let {
                messageTime.text = timeFormatter.format(it)
            } ?: run {
                messageTime.text = "" // Hide time if timestamp is null (e.g., pending server write)
            }
        }
    }

    /**
     * ViewHolder for messages received from the technician (aligned left).
     */
    inner class ReceivedMessageViewHolder(itemView: View) : MessageViewHolder(itemView) {
        private val messageBody: TextView = itemView.findViewById(R.id.text_message_body)
        private val messageTime: TextView = itemView.findViewById(R.id.text_message_time)

        override fun bind(message: ChatMessageModel, timeFormatter: SimpleDateFormat) {
            messageBody.text = message.messageText

            // Format and display the timestamp
            message.timestamp?.let {
                messageTime.text = timeFormatter.format(it)
            } ?: run {
                messageTime.text = "" // Hide time if timestamp is null
            }
        }
    }

    // --- Adapter Overrides ---

    override fun getItemViewType(position: Int): Int {
        // Check the senderId against the current user's ID to determine the view type
        return if (messages[position].senderId == currentUserId) {
            VIEW_TYPE_SENT
        } else {
            VIEW_TYPE_RECEIVED
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        return if (viewType == VIEW_TYPE_SENT) {
            val view = layoutInflater.inflate(R.layout.item_message_sent, parent, false)
            SentMessageViewHolder(view)
        } else {
            val view = layoutInflater.inflate(R.layout.item_message_received, parent, false)
            ReceivedMessageViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position], timeFormatter)
    }

    override fun getItemCount() = messages.size
}