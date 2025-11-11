package com.example.vendavalleyengineering

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class ReportModel(
    // 1. Core Identification and Linking (Used by Admin List)
    var reportId: String = "",           // To store the Firestore Document ID when fetched
    val jobId: String = "",              // Links the report to the specific job
    val reportType: String = "",         // e.g., "Completion Report," "Issue Report"
    val status: String = "Submitted",    // e.g., "Submitted," "Approved," "Rejected"

    // 2. Reporting User Details (Used by Admin List and Details)
    val technicianUid: String = "",      // The UID of the person who created the report
    val technicianName: String = "",     // The Name of the person who created the report (renamed from reporterName)

    // 3. Report Content (Used by ReportDetailActivity)
    val title: String = "",              // Brief title of the report (from the first version)
    val summary: String = "",            // Detailed description of work done/issues found (from the second version's 'summary')
    val materialsUsed: String? = null,   // Optional: List of materials for billing purposes

    // 4. Timestamps
    @ServerTimestamp
    val timestamp: Date? = null        // Tracking creation time (renamed from 'timestamp' for clarity)
)
// The secondary constructor is removed here.
// The compiler handles the no-argument constructor required by Firestore because all fields have defaults.