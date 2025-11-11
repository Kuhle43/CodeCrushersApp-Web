package com.example.vendavalleyengineering

import android.os.Bundle
import android.widget.EditText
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

class ChatActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Data passed from ServiceStatusActivity
    private lateinit var jobId: String
    private lateinit var technicianUid: String
    private lateinit var technicianName: String

    private lateinit var currentUserId: String
    private lateinit var chatId: String

    private lateinit var messageInput: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var recipientNameTextView: TextView

    // NOTE: You would need to create a ChatAdapter separately
    private lateinit var chatAdapter: ChatAdapter
    private val messagesList = mutableListOf<ChatMessageModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        currentUserId = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Authentication error.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // 1. Get data from Intent
        jobId = intent.getStringExtra(ServiceStatusActivity.EXTRA_JOB_ID) ?: run {
            Toast.makeText(this, "Job ID missing.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        technicianUid = intent.getStringExtra(ServiceStatusActivity.EXTRA_TECH_UID) ?: ""
        technicianName = intent.getStringExtra(ServiceStatusActivity.EXTRA_TECH_NAME) ?: "Technician"

        // Ensure we have a valid technician to chat with
        if (technicianUid.isEmpty()) {
            Toast.makeText(this, "Job not assigned to a technician.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // 2. Determine the unique Chat ID
        // The chat ID must be consistent regardless of who initiates the chat.
        // Format: [UID1]_[UID2]_[JOBID] where UID1 < UID2 lexicographically.
        val uids = listOf(currentUserId, technicianUid).sorted()
        chatId = "${uids[0]}_${uids[1]}_$jobId"

        // 3. Initialize Views
        messageInput = findViewById(R.id.input_message)
        sendButton = findViewById(R.id.button_send)
        recyclerView = findViewById(R.id.recycler_view_chat)
        recipientNameTextView = findViewById(R.id.text_chat_recipient_name)

        // Set the recipient name in the toolbar
        recipientNameTextView.text = technicianName

        // 4. Setup RecyclerView and Adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
        // You MUST create ChatAdapter(messagesList, currentUserId)
        // chatAdapter = ChatAdapter(messagesList, currentUserId)
        // recyclerView.adapter = chatAdapter

        // 5. Load and Listen for Messages
        listenForMessages()

        // 6. Setup Send Button
        sendButton.setOnClickListener {
            sendMessage()
        }
    }

    private fun listenForMessages() {
        // Real-time listener for messages in the specific chat room
        db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Toast.makeText(this, "Listen failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    messagesList.clear()
                    for (doc in snapshots.documents) {
                        val message = doc.toObject(ChatMessageModel::class.java)
                        message?.let {
                            it.messageId = doc.id
                            messagesList.add(it)
                        }
                    }
                    // chatAdapter.notifyDataSetChanged() // Enable after creating the adapter

                    // Scroll to the latest message
                    if (messagesList.isNotEmpty()) {
                        recyclerView.scrollToPosition(messagesList.size - 1)
                    }
                }
            }
    }

    private fun sendMessage() {
        val messageText = messageInput.text.toString().trim()

        if (messageText.isEmpty()) {
            Toast.makeText(this, "Message cannot be empty.", Toast.LENGTH_SHORT).show()
            return
        }

        val message = ChatMessageModel(
            senderId = currentUserId,
            messageText = messageText
            // timestamp is automatically set by @ServerTimestamp
        )

        // 1. Send the message
        db.collection("chats").document(chatId)
            .collection("messages")
            .add(message)
            .addOnSuccessListener {
                messageInput.setText("") // Clear input field
                // 2. Update the parent chat document metadata (optional but recommended)
                updateChatMetadata()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to send message: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Optional: Updates the main chat document with last message info for chat list view
    private fun updateChatMetadata() {
        val chatMetadata = hashMapOf(
            "lastMessageText" to messageInput.text.toString().trim(),
            "lastMessageSenderId" to currentUserId,
            "participants" to listOf(currentUserId, technicianUid) // Ensure this array exists for chat list query
        )

        db.collection("chats").document(chatId)
            .set(chatMetadata) // Use set to update or create the document
    }
}