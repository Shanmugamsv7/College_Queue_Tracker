package com.example.collegequeue.data.model

import androidx.compose.ui.graphics.Color

enum class QueueStatus(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High");

    companion object {
        fun fromQueueLength(length: Int): QueueStatus {
            return when {
                length <= 5 -> LOW
                length <= 15 -> MEDIUM
                else -> HIGH
            }
        }

        fun fromLabel(label: String): QueueStatus {
            return entries.find { it.label.equals(label, ignoreCase = true) } ?: LOW
        }
    }
}

data class QueueStatusTheme(
    val containerColor: Color,
    val contentColor: Color,
    val badgeColor: Color
)
