package com.example.collegequeue.data.model

data class UserProfile(
    val userId: String = "",
    val name: String = "Anonymous Student",
    val email: String = "",
    val contributionCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isAnonymous: Boolean = true
)
