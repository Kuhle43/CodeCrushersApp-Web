package com.example.vendavalleyengineering

/**
 * Data class representing a user record from the Firestore "users" collection.
 * This is used for authentication, role management, and display in the Admin area.
 */
data class User(
    val id: String = "",
    val name: String = "N/A", // Default to N/A if missing in the database
    val email: String = "",
    val role: String = "customer", // Default to 'customer'
    val isActive: Boolean = true // Default status is active
)