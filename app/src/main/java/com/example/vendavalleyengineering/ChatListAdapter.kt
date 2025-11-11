package com.example.vendavalleyengineering

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

class ChatListAdapter(
    private val chats: List<ChatListItemModel>,
    // Callback function to handle clicks: passes the recipient's ID and Name to the Activity
    private val itemClickListener: (String, String) -> Unit
) : RecyclerView.Adapter<ChatListAdapter.ChatViewHolder>() {

    // Formatters for displaying time/date
    private val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val dateFormatter = SimpleDateFormat("MMM dd", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chat_list, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val chat = chats[position]
        holder.bind(chat)

        // Set click listener on the entire item view
        holder.itemView.setOnClickListener {
            itemClickListener(chat.otherUserId, chat.otherUserName)
        }
    }

    override fun getItemCount(): Int = chats.size

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // IDs must match item_chat_list.xml (text_chat_name, text_chat_preview, text_chat_time)
        private val chatName: TextView = itemView.findViewById(R.id.text_chat_name)
        private val chatPreview: TextView = itemView.findViewById(R.id.text_chat_preview)
        private val chatTime: TextView = itemView.findViewById(R.id.text_chat_time)

        fun bind(chat: ChatListItemModel) {
            chatName.text = chat.otherUserName
            chatPreview.text = chat.lastMessage

            chat.lastActivity?.let {
                chatTime.text = formatTimestamp(it)
            }
        }

        private fun formatTimestamp(date: Date): String {
            val now = Calendar.getInstance()
            val then = Calendar.getInstance().apply { time = date }

            // Check if it's the same day
            return if (now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)) {
                // Same day: show time (e.g., 10:30 AM)
                timeFormatter.format(date)
            } else {
                // Different day: show date (e.g., Nov 05)
                dateFormatter.format(date)
            }
        }
    }
}