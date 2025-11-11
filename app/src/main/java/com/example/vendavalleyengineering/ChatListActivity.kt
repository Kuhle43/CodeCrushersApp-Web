package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.util.Date

// This activity lists all active chat conversations for the user (Customer/Technician).
class ChatListActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var recyclerView: RecyclerView
    private lateinit var backButton: ImageButton
    private lateinit var statusTextView: TextView

    private lateinit var chatListAdapter: ChatListAdapter
    private lateinit var currentUserId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat_list)

        currentUserId = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Authentication error.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Initialize Views
        recyclerView = findViewById(R.id.recycler_view_chat_list)
        backButton = findViewById(R.id.button_back_chat_list)
        statusTextView = findViewById(R.id.text_chat_list_status)

        // Setup UI
        backButton.setOnClickListener { finish() }

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Load the chat list data
        loadChatList()
    }

    private fun loadChatList() {
        statusTextView.text = "Loading conversations..."
        statusTextView.visibility = View.VISIBLE

        db.collection("chats")
            // 1. Filter chats where the current user is a participant
            .whereArrayContains("participants", currentUserId)
            // 2. Sort by the most recent activity first (using the field updated by sendMessage)
            .orderBy("lastActivity", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    statusTextView.text = "No active conversations."
                    statusTextView.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                statusTextView.visibility = View.GONE
                val chatItems = mutableListOf<ChatListItemModel>()
                val chatDocuments = querySnapshot.documents
                var pendingUserFetches = chatDocuments.size

                // Fetch the other user's name for each chat document
                for (document in chatDocuments) {
                    val chatId = document.id
                    val participants = document.get("participants") as? List<String>
                    val otherUserId = participants?.firstOrNull { it != currentUserId }

                    if (otherUserId != null) {
                        // Fetch the other user's name
                        db.collection("users").document(otherUserId).get()
                            .addOnSuccessListener { userDoc ->
                                val recipientName = userDoc.getString("name") ?: "Customer"

                                // Retrieve last message and activity directly from the parent chat document
                                val lastMessageText = document.getString("lastMessage") ?: "Tap to start chat."
                                val lastActivityDate = document.getTimestamp("lastActivity")?.toDate()

                                // Create the list item model using ALL required parameters
                                val item = ChatListItemModel(
                                    chatId = chatId,
                                    otherUserId = otherUserId,
                                    otherUserName = recipientName,
                                    lastMessage = lastMessageText,
                                    lastActivity = lastActivityDate
                                )
                                chatItems.add(item)
                            }
                            .addOnFailureListener {
                                Log.e("ChatList", "Failed to fetch user: $otherUserId", it)
                            }
                            .addOnCompleteListener {
                                // Decrement the counter and check if all data is loaded
                                pendingUserFetches--
                                if (pendingUserFetches == 0) {
                                    // Sort and set adapter only after ALL names are fetched
                                    // Sorting here again ensures the list is ordered correctly after async name fetches
                                    chatItems.sortByDescending { it.lastActivity }
                                    chatListAdapter = ChatListAdapter(chatItems) { recipientId, recipientName ->
                                        navigateToChat(recipientId, recipientName)
                                    }
                                    recyclerView.adapter = chatListAdapter
                                }
                            }
                    } else {
                        // If otherUserId is null, still decrement the counter
                        pendingUserFetches--
                    }
                }
            }
            .addOnFailureListener { e ->
                statusTextView.text = "Error loading chats: ${e.message}"
                Log.e("ChatList", "Main query failed", e)
            }
    }

    private fun navigateToChat(recipientId: String, recipientName: String) {
        val intent = Intent(this, MessagingActivity::class.java).apply {
            // Use constants from MessagingActivity for safety
            putExtra(MessagingActivity.EXTRA_RECIPIENT_ID, recipientId)
            putExtra(MessagingActivity.EXTRA_RECIPIENT_NAME, recipientName)
        }
        startActivity(intent)
    }
}