package com.example.vendavalleyengineering

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class ContactSupportActivity : AppCompatActivity() {

    // 🚨 FIX: Use your personal email address for testing until the official admin email is ready.
    private val ADMIN_EMAIL_ADDRESS = "your.test.email@example.com"

    private lateinit var nameInput: TextInputEditText
    private lateinit var emailInput: TextInputEditText
    private lateinit var messageInput: TextInputEditText
    private lateinit var submitButton: Button
    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact_support)

        // Initialize Views based on your XML IDs
        nameInput = findViewById(R.id.name_input)
        emailInput = findViewById(R.id.email_input)
        messageInput = findViewById(R.id.message_input)
        submitButton = findViewById(R.id.submit_button)
        backButton = findViewById(R.id.back_button)

        // Setup Submit Button Click Listener
        submitButton.setOnClickListener {
            sendEmail()
        }

        // Setup Back Button Click Listener
        backButton.setOnClickListener {
            finish() // Close this activity and return to the previous screen
        }
    }

    private fun sendEmail() {
        val name = nameInput.text.toString().trim()
        val senderEmail = emailInput.text.toString().trim()
        val messageBody = messageInput.text.toString().trim()

        // 1. Validation Check
        if (name.isEmpty() || senderEmail.isEmpty() || messageBody.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            return
        }

        // Basic Email Format Check (optional, but recommended)
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(senderEmail).matches()) {
            Toast.makeText(this, "Please enter a valid email address.", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. Construct the Email Content
        val emailSubject = "Support Request from $name"

        val fullBody = buildString {
            append("Customer Name: $name\n")
            append("Customer Email: $senderEmail\n\n")
            append("--- Message Details ---\n")
            append(messageBody)
        }

        // 3. Create the Intent (Email Client Chooser)
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            // Use mailto: URI scheme to ensure only email apps are selected
            data = Uri.parse("mailto:")

            // Set the recipient (Admin/Test Email)
            putExtra(Intent.EXTRA_EMAIL, arrayOf(ADMIN_EMAIL_ADDRESS))

            // Set the subject line
            putExtra(Intent.EXTRA_SUBJECT, emailSubject)

            // Set the body content
            putExtra(Intent.EXTRA_TEXT, fullBody)

            // Add the sender's email to the CC field (so the sender gets a copy)
            putExtra(Intent.EXTRA_CC, arrayOf(senderEmail))
        }

        // 4. Check if an email app exists and launch it
        try {
            startActivity(Intent.createChooser(intent, "Send email via..."))

            // Optional: Clear fields after launching the email app
            nameInput.text?.clear()
            emailInput.text?.clear()
            messageInput.text?.clear()

        } catch (e: Exception) {
            Toast.makeText(this, "No email client installed or available.", Toast.LENGTH_LONG).show()
        }
    }
}