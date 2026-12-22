package com.example.collegequeue.utils

import com.example.collegequeue.data.model.QueueStatus
import kotlin.math.max

object QueueUtils {

    /**
     * Calculate Queue Status based on current queue length:
     * - 0 to 5 people: Low
     * - 6 to 15 people: Medium
     * - More than 15 people: High
     */
    fun calculateQueueStatus(queueLength: Int): QueueStatus {
        return QueueStatus.fromQueueLength(queueLength)
    }

    /**
     * Automatically calculate estimated waiting time in minutes:
     * (queueLength * averageServiceTime) / max(1, countersOpen)
     */
    fun calculateWaitingTime(queueLength: Int, averageServiceTime: Int, countersOpen: Int): Int {
        val effectiveCounters = max(1, countersOpen)
        val rawTime = (queueLength * max(1, averageServiceTime)) / effectiveCounters
        return max(0, rawTime)
    }
}
