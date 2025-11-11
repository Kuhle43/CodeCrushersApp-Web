package com.example.vendavalleyengineering

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class EditUserRoleActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var targetUserUid: String
    private lateinit var currentRole: String

    // UI elements
    private lateinit var userNameTextView: TextView
    private lateinit var userEmailTextView: TextView
    private lateinit var currentRoleTextView: TextView
    private lateinit var roleSpinner: Spinner
    private lateinit var updateRoleButton: Button
    private lateinit var backButton: Button

    companion object {
        const val LOG_TAG = "EditUserRole"
        // 🌟 FIX 🌟: Change constant to match the key used in ManageUsersActivity
        const val EXTRA_USER_UID = "USER_ID"

        // These keys should also be verified against ManageUsersActivity if they cause issues
        const val EXTRA_USER_NAME = "USER_NAME"
        const val EXTRA_USER_ROLE = "CURRENT_ROLE" // Note: Was "USER_ROLE" in your old code
        const val EXTRA_USER_EMAIL = "USER_EMAIL"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Assuming R.layout.activity_edit_user_role exists
        setContentView(R.layout.activity_edit_user_role)

        // 1. Get Intent Extras
        // Retrieving using the corrected constant EXTRA_USER_UID ("USER_ID")
        targetUserUid = intent.getStringExtra(EXTRA_USER_UID) ?: run {
            // This run block will no longer execute if ManageUsersActivity correctly passed "USER_ID"
            Toast.makeText(this, "Error: User ID not provided.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Note: I've updated the constant to "CURRENT_ROLE" to match typical passing logic
        currentRole = intent.getStringExtra(EXTRA_USER_ROLE) ?: "customer"

        // 2. Initialize Views
        initializeViews()

        // 3. Setup UI with received data
        setupViews()

        // 4. Setup Listeners
        setupListeners()

        Log.d(LOG_TAG, "Successfully started EditUserRoleActivity for UID: $targetUserUid")
    }

    // ... (rest of your activity methods remain the same) ...

    private fun initializeViews() {
        userNameTextView = findViewById(R.id.edit_user_name)
        userEmailTextView = findViewById(R.id.edit_user_email)
        currentRoleTextView = findViewById(R.id.edit_current_role)
        roleSpinner = findViewById(R.id.role_spinner)
        updateRoleButton = findViewById(R.id.button_update_role)
        backButton = findViewById(R.id.button_edit_role_back)
    }

    private fun setupViews() {
        val userName = intent.getStringExtra(EXTRA_USER_NAME) ?: "N/A"
        val userEmail = intent.getStringExtra(EXTRA_USER_EMAIL) ?: "N/A"

        userNameTextView.text = "Name: $userName"
        userEmailTextView.text = "Email: $userEmail"
        currentRoleTextView.text = "Current Role: ${currentRole.toUpperCase()}"

        // --- Setup Role Spinner ---
        val roles = arrayOf("customer", "technician", "admin")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        roleSpinner.adapter = adapter

        // Select the current role in the spinner for initial state
        val roleIndex = roles.indexOf(currentRole.toLowerCase())
        if (roleIndex >= 0) {
            roleSpinner.setSelection(roleIndex)
        }

        // Note: The AdminUserAdapter only passes UID, Name, and Role.
        // We will fetch the email here if it wasn't passed, or rely on the placeholder.
        if (userEmail == "N/A") {
            fetchUserDetails(targetUserUid)
        }
    }

    private fun setupListeners() {
        backButton.setOnClickListener { finish() }

        updateRoleButton.setOnClickListener {
            val selectedRole = roleSpinner.selectedItem.toString().toLowerCase()
            if (selectedRole != currentRole.toLowerCase()) {
                showConfirmationDialog(selectedRole)
            } else {
                Toast.makeText(this, "Role is already set to $currentRole.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchUserDetails(uid: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                val email = document.getString("email") ?: "N/A"
                userEmailTextView.text = "Email: $email"
                currentRole = document.getString("role") ?: "customer"
                currentRoleTextView.text = "Current Role: ${currentRole.toUpperCase()}"
            }
            .addOnFailureListener {
                Log.e(LOG_TAG, "Failed to fetch full user details.", it)
            }
    }

    private fun showConfirmationDialog(newRole: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Confirm Role Change")
            .setMessage("Are you sure you want to change ${userNameTextView.text.substring(6)}'s role to ${newRole.toUpperCase()}?")
            .setPositiveButton("Change") { dialog, _ ->
                updateUserRole(newRole)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }

    private fun updateUserRole(newRole: String) {
        val userRef = db.collection("users").document(targetUserUid)

        userRef.update("role", newRole)
            .addOnSuccessListener {
                Toast.makeText(this, "User role successfully updated to ${newRole.toUpperCase()}.", Toast.LENGTH_LONG).show()
                currentRole = newRole
                currentRoleTextView.text = "Current Role: ${newRole.toUpperCase()}"

                // Ensure 'availability_status' field exists for metrics if changing to Technician
                if (newRole.toLowerCase() == "technician") {
                    userRef.update("availability_status", "Available") // Set default status
                }
            }
            .addOnFailureListener { e ->
                Log.e(LOG_TAG, "Error updating role for $targetUserUid", e)
                Toast.makeText(this, "Failed to update role: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}