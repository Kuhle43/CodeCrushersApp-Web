package com.example.vendavalleyengineering

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

// This data class MUST match the fields saved by your BookNowActivity
data class Job(
    @DocumentId
    val id: String? = null,
    val customer_uid: String? = null,
    val customer_name: String? = null,
    val customer_email: String? = null,
    val service_type: String? = null,
    val location_address: String? = null,
    val booking_date: String? = null,
    val description: String? = null,
    val status: String? = "Pending", // Default initial status
    val assigned_technician_uid: String? = null,
    @ServerTimestamp
    val timestamp: Date? = null
)