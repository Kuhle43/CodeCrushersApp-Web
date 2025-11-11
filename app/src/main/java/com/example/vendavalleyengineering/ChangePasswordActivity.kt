package com.example.vendavalleyengineering

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.EmailAuthProvider

class ChangePasswordActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    // Input Fields
    private lateinit var currentPasswordEditText: EditText
    private lateinit var newPasswordEditText: EditText
    private lateinit var confirmNewPasswordEditText: EditText

    // Buttons
    private lateinit var updatePasswordButton: Button
    private lateinit var cancelButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        auth = FirebaseAuth.getInstance()

        // Initialization
        currentPasswordEditText = findViewById(R.id.edit_current_password)
        newPasswordEditText = findViewById(R.id.edit_new_password)
        confirmNewPasswordEditText = findViewById(R.id.edit_confirm_new_password)
        updatePasswordButton = findViewById(R.id.button_update_password)
        cancelButton = findViewById(R.id.button_cancel_password_change)

        // Listeners
        updatePasswordButton.setOnClickListener {
            attemptPasswordChange()
        }

        cancelButton.setOnClickListener {
            // Go back to the previous screen (ProfileActivity)
            finish()
        }
    }

    private fun attemptPasswordChange() {
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "User session expired. Please log in again.", Toast.LENGTH_LONG).show()
            return
        }

        // Ensure email is available for re-authentication
        val email = user.email
        if (email.isNullOrEmpty()) {
            Toast.makeText(this, "Cannot verify account. Contact support.", Toast.LENGTH_LONG).show()
            return
        }

        val oldPassword = currentPasswordEditText.text.toString().trim()
        val newPassword = newPasswordEditText.text.toString().trim()
        val confirmPassword = confirmNewPasswordEditText.text.toString().trim()

        // 1. Initial Input Validation
        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPassword != confirmPassword) {
            Toast.makeText(this, "New passwords do not match.", Toast.LENGTH_SHORT).show()
            return
        }

        // 2. New Password Policy Validation (Strictly 8 characters and complexity)
        if (newPassword.length != 8) {
            val lengthMessage = "Password must be exactly 8 characters long."
            Toast.makeText(this, lengthMessage, Toast.LENGTH_LONG).show()
            newPasswordEditText.error = lengthMessage
            return
        }

        if (!isValidPasswordComplexity(newPassword)) {
            val message = "New password must contain at least one number or one special character."
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            newPasswordEditText.error = message
            return
        }

        // Final check: New password cannot be the same as the old password
        if (oldPassword == newPassword) {
            Toast.makeText(this, "New password cannot be the same as the current password.", Toast.LENGTH_LONG).show()
            return
        }

        // 3. Re-authenticate and Update
        // Firebase requires re-authentication before sensitive operations like password change.
        val credential = EmailAuthProvider.getCredential(email, oldPassword)

        user.reauthenticate(credential)
            .addOnCompleteListener { reauthTask ->
                if (reauthTask.isSuccessful) {
                    // Re-authentication successful, proceed to update password
                    user.updatePassword(newPassword)
                        .addOnCompleteListener { updateTask ->
                            if (updateTask.isSuccessful) {
                                Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_LONG).show()
                                finish() // Go back to the previous screen
                            } else {
                                Toast.makeText(this, "Failed to update password: ${updateTask.exception?.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    // Re-authentication failed (Old password was wrong)
                    Toast.makeText(this, "Authentication failed. The current password you entered is incorrect.", Toast.LENGTH_LONG).show()
                }
            }
    }

    /**
     * Checks if the password contains at least one number OR one special character.
     */
    private fun isValidPasswordComplexity(password: String): Boolean {
        val containsNumber = password.contains(Regex(".*[0-9].*"))
        val containsSpecialChar = password.contains(Regex(".*[^a-zA-Z0-9\\s].*"))
        return containsNumber || containsSpecialChar
    }
}