package com.example.collegequeue.utils

import com.example.collegequeue.data.model.Place
import com.example.collegequeue.data.model.QueueStatus

object SampleData {

    fun getSamplePlaces(): List<Place> {
        val now = System.currentTimeMillis()
        return listOf(
            Place(
                id = "place_food_court",
                name = "Food Court",
                category = "Food Court",
                description = "Main student food plaza serving snacks, beverages, meals, and juices.",
                averageServiceTime = 3,
                openingTime = "09:00 AM",
                closingTime = "08:00 PM",
                queueLength = 8,
                waitingTime = QueueUtils.calculateWaitingTime(8, 3, 3),
                countersOpen = 3,
                status = QueueUtils.calculateQueueStatus(8).label,
                remarks = "3 counters open. High rush during lunch hour.",
                updatedBy = "Student Admin",
                updatedAt = now - 5 * 60 * 1000, // 5 mins ago
                createdAt = now - 24 * 60 * 60 * 1000
            ),
            Place(
                id = "place_xerox_shop",
                name = "Xerox Shop",
                category = "Xerox Shop",
                description = "Printing, copying, binding, and stationery supplies near CS Block.",
                averageServiceTime = 2,
                openingTime = "08:30 AM",
                closingTime = "05:30 PM",
                queueLength = 3,
                waitingTime = QueueUtils.calculateWaitingTime(3, 2, 2),
                countersOpen = 2,
                status = QueueUtils.calculateQueueStatus(3).label,
                remarks = "Quick service, both printing machines operational.",
                updatedBy = "Priya R.",
                updatedAt = now - 12 * 60 * 1000, // 12 mins ago
                createdAt = now - 24 * 60 * 60 * 1000
            ),
            Place(
                id = "place_library",
                name = "College Library",
                category = "Library",
                description = "Central Library circulation desk for book issuing, returns, and digital tokens.",
                averageServiceTime = 1,
                openingTime = "08:00 AM",
                closingTime = "08:00 PM",
                queueLength = 1,
                waitingTime = QueueUtils.calculateWaitingTime(1, 1, 1),
                countersOpen = 1,
                status = QueueUtils.calculateQueueStatus(1).label,
                remarks = "Clear line. Book renewal counter is open.",
                updatedBy = "Library Assistant",
                updatedAt = now - 20 * 60 * 1000,
                createdAt = now - 24 * 60 * 60 * 1000
            ),
            Place(
                id = "place_admin_office",
                name = "Administration Office",
                category = "Office",
                description = "Student records, fee payments, certificates, and scholarship counter.",
                averageServiceTime = 5,
                openingTime = "09:30 AM",
                closingTime = "04:30 PM",
                queueLength = 18,
                waitingTime = QueueUtils.calculateWaitingTime(18, 5, 2),
                countersOpen = 2,
                status = QueueUtils.calculateQueueStatus(18).label,
                remarks = "Long line for scholarship submission. Expect wait.",
                updatedBy = "Karthik M.",
                updatedAt = now - 2 * 60 * 1000,
                createdAt = now - 24 * 60 * 60 * 1000
            ),
            Place(
                id = "place_main_canteen",
                name = "Main Canteen",
                category = "Canteen",
                description = "Campus central mess and canteen offering tea, breakfast, and lunch combos.",
                averageServiceTime = 2,
                openingTime = "07:30 AM",
                closingTime = "07:00 PM",
                queueLength = 12,
                waitingTime = QueueUtils.calculateWaitingTime(12, 2, 2),
                countersOpen = 2,
                status = QueueUtils.calculateQueueStatus(12).label,
                remarks = "Token queue moving steadily.",
                updatedBy = "Rahul S.",
                updatedAt = now - 8 * 60 * 1000,
                createdAt = now - 24 * 60 * 60 * 1000
            ),
            Place(
                id = "place_bus_stop",
                name = "College Bus Stop",
                category = "Bus Stop",
                description = "Campus main gate bus boarding point for college buses and public transport.",
                averageServiceTime = 1,
                openingTime = "06:00 AM",
                closingTime = "09:00 PM",
                queueLength = 22,
                waitingTime = QueueUtils.calculateWaitingTime(22, 1, 1),
                countersOpen = 1,
                status = QueueUtils.calculateQueueStatus(22).label,
                remarks = "Buses arriving shortly. Evening departure rush.",
                updatedBy = "Campus Security",
                updatedAt = now - 1 * 60 * 1000,
                createdAt = now - 24 * 60 * 60 * 1000
            )
        )
    }
}
