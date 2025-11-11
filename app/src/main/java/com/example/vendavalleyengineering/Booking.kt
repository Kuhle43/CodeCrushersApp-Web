package com.example.vendavalleyengineering


data class Booking(
    val id: String,
    val serviceType: String,
    val customerName: String,
    val status: String,
    val dateRequested: String
)