package com.example.vendavalleyengineering

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback // 🌟 NEW IMPORT
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EditProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var userId: String

    // Read-only display elements
    private lateinit var profilePicture: ImageView
    private lateinit var userNameProfile: TextView
    private lateinit var userEmailProfile: TextView

    // Editable input fields
    private lateinit var editProfileName: EditText
    private lateinit var editProfileEmail: EditText
    private lateinit var editProfilePhone: EditText
    private lateinit var editProfileAddress: EditText

    // Buttons
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    private lateinit var backToProfileButton: Button
    private lateinit var changePasswordButton: Button

    // State management for image
    private var selectedImageUri: Uri? = null
    private var currentProfileImageUrl: String? = null

    // Variable to store the user's role
    private var userRole: String? = null

    // Activity Result Launcher for picking an image
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            selectedImageUri = result.data?.data
            profilePicture.setImageURI(selectedImageUri)

            currentProfileImageUrl = selectedImageUri.toString()
            Toast.makeText(this, "Image selected. Save to apply change.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editprofile)

        userRole = intent.getStringExtra("USER_ROLE")

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        userId = auth.currentUser?.uid ?: ""

        if (userId.isEmpty()) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Initialize UI components
        profilePicture = findViewById(R.id.profile_picture)
        userNameProfile = findViewById(R.id.user_name_profile)
        userEmailProfile = findViewById(R.id.user_email_profile)
        editProfileName = findViewById(R.id.edit_profile_name)
        editProfileEmail = findViewById(R.id.edit_profile_email)
        editProfilePhone = findViewById(R.id.edit_profile_phone)
        editProfileAddress = findViewById(R.id.edit_profile_address)
        saveButton = findViewById(R.id.button_save_profile)
        cancelButton = findViewById(R.id.button_cancel_edit)
        backToProfileButton = findViewById(R.id.button_back_to_profile)
        changePasswordButton = findViewById(R.id.button_change_password)

        editProfileEmail.isEnabled = false

        loadUserProfile()

        // --- Setup Listeners ---

        profilePicture.setOnClickListener {
            openImageChooser()
        }

        saveButton.setOnClickListener {
            saveUserProfile()
        }

        // EXIT POINT 1: CANCEL Button -> Role-based navigation
        cancelButton.setOnClickListener { navigateToDashboardAndFinish() }

        // EXIT POINT 2: BACK TO PROFILE Button -> Role-based navigation
        backToProfileButton.setOnClickListener { navigateToDashboardAndFinish() }

        changePasswordButton.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }

        // 🌟 NEW MODERN BACK BUTTON HANDLING 🌟
        setupOnBackPressedCallback()
    }

    /**
     * 🌟 Uses the OnBackPressedDispatcher for modern, non-deprecated back button handling.
     */
    private fun setupOnBackPressedCallback() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // EXIT POINT 3: Back button press -> Role-based navigation
                navigateToDashboardAndFinish()
            }
        }
        onBackPressedDispatcher.addCallback(this, callback)
    }

    /**
     * Fetches user data from Firestore and populates the UI fields.
     */
    private fun loadUserProfile() {
        db.collection("users").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val name = document.getString("name")
                    val email = document.getString("email") ?: auth.currentUser?.email
                    val phone = document.getString("phone")
                    val address = document.getString("address")
                    val imageUrl = document.getString("profileImageUrl")

                    currentProfileImageUrl = imageUrl

                    // Populate Fields
                    editProfileName.setText(name)
                    editProfileEmail.setText(email)
                    editProfilePhone.setText(phone)
                    editProfileAddress.setText(address)
                    userNameProfile.text = name ?: "Guest User"
                    userEmailProfile.text = email ?: "No Email"

                    // Load profile image using Glide
                    if (!imageUrl.isNullOrEmpty()) {
                        Glide.with(this)
                            .load(imageUrl)
                            .placeholder(R.drawable.profile_placeholder)
                            .into(profilePicture)
                    } else {
                        profilePicture.setImageResource(R.drawable.profile_placeholder)
                    }
                } else {
                    Toast.makeText(this, "Profile document not found.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading profile: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    /**
     * Launches the Intent to pick an image from the device's gallery.
     */
    private fun openImageChooser() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        imagePickerLauncher.launch(intent)
    }

    /**
     * Initiates the save process, including input validation.
     */
    private fun saveUserProfile() {
        val newName = editProfileName.text.toString().trim()
        val newPhone = editProfilePhone.text.toString().trim()
        val newAddress = editProfileAddress.text.toString().trim()

        if (newName.isEmpty() || newPhone.isEmpty() || newAddress.isEmpty()) {
            Toast.makeText(this, "All fields must be filled.", Toast.LENGTH_SHORT).show()
            return
        }

        updateFirestoreProfile(newName, newPhone, newAddress, currentProfileImageUrl)
    }

    /**
     * Updates the user's document in Firestore with new data.
     */
    private fun updateFirestoreProfile(name: String, phone: String, address: String, imageUrl: String?) {
        val userUpdateMap = mutableMapOf<String, Any>(
            "name" to name,
            "phone" to phone,
            "address" to address
        )

        if (imageUrl != null) {
            userUpdateMap["profileImageUrl"] = imageUrl
        }

        db.collection("users").document(userId).update(userUpdateMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                // EXIT POINT 4: SUCCESS SAVE -> Role-based navigation
                navigateToDashboardAndFinish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to save profile: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    /**
     * Determines the correct dashboard activity based on the user's role
     * and navigates there before finishing the current activity.
     */
    private fun navigateToDashboardAndFinish() {
        val destinationActivity = when (userRole?.toLowerCase()) {
            "admin" -> AdminDashboardActivity::class.java
            "technician" -> TechnicianDashboardActivity::class.java
            "customer" -> CustomerDashboardActivity::class.java
            else -> MainActivity::class.java
        }

        val intent = Intent(this, destinationActivity).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}