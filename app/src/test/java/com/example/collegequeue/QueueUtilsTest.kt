package com.example.collegequeue

import com.example.collegequeue.data.model.QueueStatus
import com.example.collegequeue.utils.QueueUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class QueueUtilsTest {

    @Test
    fun calculateQueueStatus_lowRange_returnsLow() {
        assertEquals(QueueStatus.LOW, QueueUtils.calculateQueueStatus(0))
        assertEquals(QueueStatus.LOW, QueueUtils.calculateQueueStatus(3))
        assertEquals(QueueStatus.LOW, QueueUtils.calculateQueueStatus(5))
    }

    @Test
    fun calculateQueueStatus_mediumRange_returnsMedium() {
        assertEquals(QueueStatus.MEDIUM, QueueUtils.calculateQueueStatus(6))
        assertEquals(QueueStatus.MEDIUM, QueueUtils.calculateQueueStatus(10))
        assertEquals(QueueStatus.MEDIUM, QueueUtils.calculateQueueStatus(15))
    }

    @Test
    fun calculateQueueStatus_highRange_returnsHigh() {
        assertEquals(QueueStatus.HIGH, QueueUtils.calculateQueueStatus(16))
        assertEquals(QueueStatus.HIGH, QueueUtils.calculateQueueStatus(50))
    }

    @Test
    fun calculateWaitingTime_correctFormula() {
        // 10 people in line, 2 mins avg service time, 2 counters open -> (10 * 2) / 2 = 10 mins
        val waitTime = QueueUtils.calculateWaitingTime(
            queueLength = 10,
            averageServiceTime = 2,
            countersOpen = 2
        )
        assertEquals(10, waitTime)
    }

    @Test
    fun calculateWaitingTime_singleCounter() {
        // 5 people in line, 3 mins avg service time, 1 counter open -> 15 mins
        val waitTime = QueueUtils.calculateWaitingTime(
            queueLength = 5,
            averageServiceTime = 3,
            countersOpen = 1
        )
        assertEquals(15, waitTime)
    }
}
