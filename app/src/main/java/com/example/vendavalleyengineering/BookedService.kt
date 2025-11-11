package com.example.vendavalleyengineering

data class BookedService(
    val bookingId: String,
    val customerName: String,
    val contact: String,
    val location: String,
    val serviceName: String,
    val date: String,
    val technician: String,
    val status: String,
    val notes: String
)