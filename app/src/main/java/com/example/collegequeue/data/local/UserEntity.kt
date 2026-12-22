package com.example.collegequeue.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.collegequeue.data.model.UserProfile

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val name: String,
    val email: String,
    val contributionCount: Int,
    val createdAt: Long,
    val isAnonymous: Boolean
) {
    fun toUserProfile(): UserProfile = UserProfile(
        userId = userId,
        name = name,
        email = email,
        contributionCount = contributionCount,
        createdAt = createdAt,
        isAnonymous = isAnonymous
    )

    companion object {
        fun fromUserProfile(user: UserProfile): UserEntity = UserEntity(
            userId = user.userId,
            name = user.name,
            email = user.email,
            contributionCount = user.contributionCount,
            createdAt = user.createdAt,
            isAnonymous = user.isAnonymous
        )
    }
}
