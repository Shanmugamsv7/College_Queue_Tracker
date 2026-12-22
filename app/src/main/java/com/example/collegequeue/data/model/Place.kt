package com.example.collegequeue.data.model

import java.util.UUID

data class Place(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val category: String = "Other",
    val description: String = "",
    val averageServiceTime: Int = 2, // Minutes per person
    val openingTime: String = "08:00 AM",
    val closingTime: String = "06:00 PM",
    val queueLength: Int = 0,
    val waitingTime: Int = 0, // Calculated estimated wait time in minutes
    val countersOpen: Int = 1,
    val status: String = QueueStatus.LOW.label,
    val remarks: String = "",
    val updatedBy: String = "Student",
    val updatedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        val CATEGORIES = listOf(
            "All",
            "Food Court",
            "Xerox Shop",
            "Library",
            "Office",
            "Canteen",
            "Bus Stop",
            "Other"
        )
    }
}
