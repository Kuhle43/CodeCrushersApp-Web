package com.example.vendavalleyengineering

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class AboutUsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_us) // Ensure this matches your layout file name

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        // Set the listener for item selection
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {

                // 1. Dashboard (The first icon you asked to be clickable)
                R.id.customer_dashboard -> {
                    // Create an Intent to go back to the MainActivity
                    val intent = Intent(this, MainActivity::class.java)

                    // Flags ensure the activity stack is cleared, preventing issues
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK

                    startActivity(intent)
                    finish() // Close the current AboutUsActivity
                    true
                }

                // 2. Book Service
                R.id.book_service -> {
                    val intent = Intent(this, BookNowActivity::class.java)
                    startActivity(intent)
                    true
                }

                // 3. Service Status
                R.id.service_status -> {
                    val intent = Intent(this, ServiceStatusActivity::class.java)
                    startActivity(intent)
                    true
                }

                // 4. Profile
                R.id.profile -> {
                    val intent = Intent(this, ProfileActivity::class.java)
                    startActivity(intent)
                    true
                }

                else -> false // Item not handled
            }
        }
    }
}