package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import com.google.android.material.datepicker.MaterialDatePicker // 🌟 NEW IMPORT for modern picker
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date // 🌟 NEW IMPORT for Date object

class BookNowActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // 🌟 NEW PROPERTIES for MaterialDatePicker UI elements 🌟
    private lateinit var dateDisplayText: TextView
    private lateinit var selectDateButton: Button

    // Property to hold the selected date timestamp (Long is milliseconds since epoch)
    private var selectedDate: Long? = null

    // Property to hold the final date string for submission (YYYY-MM-DD format)
    private var selectedDateString: String = ""

    // Define the desired submission date format
    private val submissionDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_now)

        // Initialize Firebase Auth and Firestore
        auth = Firebase.auth
        db = FirebaseFirestore.getInstance()

        // Check if the user is logged in
        if (auth.currentUser == null) {
            Toast.makeText(this, "Please log in to book a service.", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Initialize views (MaterialDatePicker related views are updated)
        val spinner: Spinner = findViewById(R.id.service_spinner)
        // ❌ DatePicker is removed
        val nameInput: EditText = findViewById(R.id.name_input)
        val emailInput: EditText = findViewById(R.id.email_input)
        val descriptionInput: EditText = findViewById(R.id.description_input)
        val locationInput: EditText = findViewById(R.id.location_input)
        val backButton = findViewById<Button>(R.id.back_button)
        val submitBookingButton = findViewById<Button>(R.id.submit_booking_button)

        // 🌟 NEW UI ELEMENTS 🌟
        dateDisplayText = findViewById(R.id.date_display_text)
        selectDateButton = findViewById(R.id.select_date_button)

        // Set up the Spinner with service options
        val adapter: ArrayAdapter<CharSequence> = ArrayAdapter.createFromResource(
            this,
            R.array.service_options, // Assumes R.array.service_options is defined in strings.xml
            R.layout.spinner_item_black_text // Use the custom layout for black text
        )
        adapter.setDropDownViewResource(R.layout.spinner_item_black_text)
        spinner.adapter = adapter

        // 🌟 Set initial date display and submission string to today's date 🌟
        val todayMillis = MaterialDatePicker.todayInUtcMilliseconds()
        selectedDate = todayMillis
        updateDateDisplay(todayMillis)


        // 🌟 Set up the button to show the MaterialDatePicker 🌟
        selectDateButton.setOnClickListener {
            showDatePicker()
        }

        // Set up the Back button click listener
        backButton.setOnClickListener {
            finish() // Simply return to the previous activity (CustomerDashboard)
        }

        // Set up the Submit Booking button click listener
        submitBookingButton.setOnClickListener {
            submitBookingButton.isEnabled = false // Disable to prevent double submission
            handleSubmission(
                nameInput, emailInput, spinner, descriptionInput, locationInput, submitBookingButton
            )
        }
    }


    /**
     * Shows the Google Calendar-style MaterialDatePicker dialog.
     */
    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Booking Date")
            // Use today's date if selectedDate is null
            .setSelection(selectedDate ?: MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            // Store the timestamp and update the display
            selectedDate = selection
            updateDateDisplay(selection)
        }

        // Show the dialog
        datePicker.show(supportFragmentManager, "MATERIAL_DATE_PICKER")
    }

    /**
     * Formats the date (Long timestamp) and updates the TextView and the submission string.
     */
    private fun updateDateDisplay(selectionMillis: Long) {
        val date = Date(selectionMillis)

        // Formatter for user display: e.g., "Monday, 12 October 2025"
        val userDisplayFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
        dateDisplayText.text = "Selected Date: ${userDisplayFormat.format(date)}"

        // Update the submission string in YYYY-MM-DD format
        selectedDateString = submissionDateFormat.format(date)
    }


    /**
     * Handles the validation, data preparation, and submission of the job booking to Firestore.
     */
    private fun handleSubmission(
        nameInput: EditText,
        emailInput: EditText,
        spinner: Spinner,
        descriptionInput: EditText,
        locationInput: EditText,
        submitButton: Button
    ) {
        val customerName = nameInput.text.toString().trim()
        val customerEmail = emailInput.text.toString().trim()
        val selectedService = spinner.selectedItem.toString()
        val selectedPosition = spinner.selectedItemPosition
        val description = descriptionInput.text.toString().trim()
        val location = locationInput.text.toString().trim()

        // Use the globally updated string for submission
        val submissionDate = selectedDateString

        // 1. Validation
        if (customerName.isEmpty() || customerEmail.isEmpty() || description.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please fill in all details before submitting.", Toast.LENGTH_LONG).show()
            submitButton.isEnabled = true
            return
        }

        // Check if a date was selected (should always be set to today initially, but good check)
        if (submissionDate.isEmpty()) {
            Toast.makeText(this, "Please select a booking date.", Toast.LENGTH_LONG).show()
            submitButton.isEnabled = true
            return
        }

        // Check if the selected position is the first item (index 0), which is the placeholder.
        if (selectedPosition == 0) {
            Toast.makeText(this, "Please select a valid service type.", Toast.LENGTH_LONG).show()
            submitButton.isEnabled = true
            return
        }

        // 2. Prepare Booking Data Map
        val bookingData = hashMapOf(
            // --- Fields required by security rule's hasAll list ---
            "customer_uid" to auth.currentUser!!.uid,
            "customer_name" to customerName,
            "customer_email" to customerEmail,
            "service_type" to selectedService,
            "description" to description,
            "location_address" to location,
            "status" to "Pending", // Value required by security rule
            "booking_date" to submissionDate, // Use the pre-formatted string

            // This must be explicitly set to null to satisfy the security rule check:
            "assigned_technician_uid" to null
        )

        // 3. Save to Firestore
        db.collection("jobs")
            .add(bookingData)
            .addOnSuccessListener {
                Toast.makeText(this, "Booking submitted successfully! Tracking ID: ${it.id}", Toast.LENGTH_LONG).show()

                // Navigate to Service Status page after success
                val intent = Intent(this, ServiceStatusActivity::class.java)
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "ERROR: Failed to save booking: ${e.message}", Toast.LENGTH_LONG).show()
                submitButton.isEnabled = true
            }
    }
}