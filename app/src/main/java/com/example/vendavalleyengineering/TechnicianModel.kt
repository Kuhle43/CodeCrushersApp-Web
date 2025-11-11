package com.example.vendavalleyengineering

/**
 * Technician Data Model: Used for mapping documents from the 'users' collection
 * or when storing technician data within a job.
 */
data class TechnicianModel(
    val uid: String = "",
    val name: String = "",
    val expertise: String = "General",
    val isOnline: Boolean = false
)