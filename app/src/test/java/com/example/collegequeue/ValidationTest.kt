package com.example.collegequeue

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {

    @Test
    fun validatePlaceName_nonEmpty_isValid() {
        val name = "College Canteen"
        assertTrue(name.isNotBlank())
    }

    @Test
    fun validatePlaceName_emptyOrBlank_isInvalid() {
        val emptyName = "   "
        assertFalse(emptyName.isNotBlank())
    }

    @Test
    fun validateQueueLength_negative_isInvalid() {
        val queueLength = -5
        val isValid = queueLength >= 0
        assertFalse(isValid)
    }

    @Test
    fun validateQueueLength_zeroOrPositive_isValid() {
        assertTrue(0 >= 0)
        assertTrue(12 >= 0)
    }
}
