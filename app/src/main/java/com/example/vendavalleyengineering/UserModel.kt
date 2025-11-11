package com.example.vendavalleyengineering

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Data model representing a user document in the 'users' Firestore collection.
 * This model supports Customer, Technician, and Admin roles.
 */
data class UserModel(
    // Core Identity Fields - The Firebase Authentication User ID (UID)
    val uid: String = "",
    val name: String = "",
    val email: String = "",

    // Contact details
    val phone: String? = null,
    val address: String? = null,

    // Profile Management
    val profileImageUrl: String? = null,

    // Role and Status
    val role: String = "customer", // e.g., "admin", "technician", "customer"
    val is_active: Boolean = true, // Used by Admin for soft deactivation

    // Technician-Specific Fields
    val availability_status: String = "Available", // e.g., "Available", "On Job", "Off Duty"

    // Metadata
    // Automatically populated by Firestore upon creation/update
    @ServerTimestamp
    val joined_at: Date? = null
)