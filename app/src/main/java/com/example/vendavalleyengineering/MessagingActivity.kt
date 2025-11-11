package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.FieldValue // CRITICAL IMPORT FOR FIX
import com.google.firebase.firestore.SetOptions

class MessagingActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private lateinit var messageAdapter: MessageAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var messageInput: EditText
    private lateinit var sendButton: ImageButton
    private lateinit var recipientNameTextView: TextView

    private lateinit var currentUserId: String
    private lateinit var recipientId: String
    private lateinit var chatId: String
    private var senderName: String = "User"

    companion object {
        const val EXTRA_RECIPIENT_ID = "EXTRA_RECIPIENT_ID"
        const val EXTRA_RECIPIENT_NAME = "EXTRA_RECIPIENT_NAME"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_messaging)

        // 1. RETRIEVE IDs
        recipientId = intent.getStringExtra(EXTRA_RECIPIENT_ID) ?: run {
            Toast.makeText(this, "Error: Missing recipient ID.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        val recipientName = intent.getStringExtra(EXTRA_RECIPIENT_NAME) ?: "User"
        currentUserId = auth.currentUser?.uid ?: run {
            Toast.makeText(this, "Authentication error. Please log in again.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Add this logging block right after retrieving IDs (DEBUG CHECKPOINT 1)
        Log.d("CHAT_DEBUG", "Current User ID (A): $currentUserId")
        Log.d("CHAT_DEBUG", "Recipient ID (B): $recipientId")

        // 2. Determine the unique Chat ID
        chatId = getChatId(currentUserId, recipientId)

        Log.d("CHAT_DEBUG", "Calculated Chat ID: $chatId") // Log calculated Chat ID

        // 3. Initialize Views
        recyclerView = findViewById(R.id.recycler_view_messages)
        messageInput = findViewById(R.id.edit_text_message)
        sendButton = findViewById(R.id.button_send)

        recipientNameTextView = findViewById(R.id.text_recipient_name)
        val backButton: ImageButton = findViewById(R.id.button_back_chat)

        // 4. Setup UI
        recipientNameTextView.text = recipientName
        backButton.setOnClickListener { finish() }
        sendButton.setOnClickListener { sendMessage() }

        // 5. Load sender's name once
        loadSenderName()

        // 6. Setup Adapter
        setupMessageAdapter()
    }

    private fun loadSenderName() {
        db.collection("users").document(currentUserId).get()
            .addOnSuccessListener { userDoc ->
                senderName = userDoc.getString("name") ?: "VVE User"
            }
            .addOnFailureListener { e ->
                Log.e("MessagingActivity", "Failed to load sender name: ${e.message}")
            }
    }

    private fun getChatId(user1Id: String, user2Id: String): String {
        // Ensures the ID is the same regardless of who starts the chat (lexicographical order)
        return if (user1Id < user2Id) {
            "${user1Id}_${user2Id}"
        } else {
            "${user2Id}_${user1Id}"
        }
    }

    private fun setupMessageAdapter() {
        // The query runs on the messages subcollection, ordered by timestamp
        val query = db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)

        val options = FirestoreRecyclerOptions.Builder<MessageModel>()
            .setQuery(query, MessageModel::class.java)
            .build()

        messageAdapter = MessageAdapter(options, currentUserId)

        recyclerView.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        recyclerView.adapter = messageAdapter

        // Auto-scroll to the bottom when a new message is inserted
        messageAdapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
                super.onItemRangeInserted(positionStart, itemCount)
                recyclerView.scrollToPosition(messageAdapter.itemCount - 1)
            }
        })
    }

    private fun sendMessage() {
        val text = messageInput.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(this, "Message cannot be empty.", Toast.LENGTH_SHORT).show()
            return
        }

        // Add this logging block right before starting the Firestore transaction (DEBUG CHECKPOINT 2)
        Log.d("CHAT_DEBUG", "Attempting send with Sender ID: $currentUserId")
        Log.d("CHAT_DEBUG", "Recipient ID: $recipientId")
        Log.d("CHAT_DEBUG", "Chat ID for Write: $chatId")


        // 1. Prepare chat metadata (updates LastMessage/LastActivity for the ChatList)
        val chatData = hashMapOf(
            "participants" to listOf(currentUserId, recipientId),
            "lastMessage" to text,
            "lastActivity" to FieldValue.serverTimestamp()
        )

        // 2. Update the parent chat document (creates it if it doesn't exist)
        db.collection("chats").document(chatId)
            .set(chatData, SetOptions.merge())
            .addOnSuccessListener {
                // 3. Prepare the message object (using HashMap to correctly handle FieldValue)
                val messageMap = hashMapOf(
                    "senderId" to currentUserId,
                    "recipientId" to recipientId,
                    "senderName" to senderName,
                    "content" to text,
                    "timestamp" to FieldValue.serverTimestamp() // FIX: Correctly uses FieldValue.serverTimestamp() to satisfy security rule
                )

                // 4. Add the message to the messages subcollection
                db.collection("chats").document(chatId).collection("messages")
                    .add(messageMap)
                    .addOnSuccessListener {
                        messageInput.setText("")
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed to send message: ${e.message}", Toast.LENGTH_SHORT).show()
                        Log.e("MessagingActivity", "Message send error: ${e.message}")
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to update chat metadata: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("MessagingActivity", "Metadata update error: ${e.message}")
            }
    }

    override fun onStart() {
        super.onStart()
        if (::messageAdapter.isInitialized) {
            messageAdapter.startListening()
        }
    }

    override fun onStop() {
        super.onStop()
        if (::messageAdapter.isInitialized) {
            messageAdapter.stopListening()
        }
    }
}