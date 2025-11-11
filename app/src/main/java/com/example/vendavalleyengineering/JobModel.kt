package com.example.vendavalleyengineering

import com.google.firebase.firestore.DocumentId

data class JobModel(
    @DocumentId
    var jobId: String = "",

    // Core Fields
    val service_type: String? = null,
    val description: String? = null,
    val customer_uid: String? = null,
    val customer_name: String? = null,
    val location_address: String? = null,
    val customer_email: String? = null,

    // Status and Assignment Fields
    val status: String? = "Pending",
    val assigned_technician_uid: String? = null,
    val assigned_technician_name: String? = null,

    // Date Field
    val booking_date: String? = null
)