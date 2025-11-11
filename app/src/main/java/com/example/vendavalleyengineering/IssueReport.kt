package com.example.vendavalleyengineering

// IssueReport.kt
data class IssueReport(
    val id: String,
    val title: String,
    val description: String,
    val reporterId: String,
    val dateReported: String,
    val status: String // e.g., "New", "Acknowledged", "Resolved"
)