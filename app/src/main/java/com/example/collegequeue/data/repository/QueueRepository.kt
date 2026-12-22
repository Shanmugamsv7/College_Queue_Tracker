package com.example.collegequeue.data.repository

import com.example.collegequeue.data.firebase.FirebaseSyncStatus
import com.example.collegequeue.data.model.Place
import com.example.collegequeue.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface QueueRepository {
    fun getPlaces(): Flow<List<Place>>
    fun getPlaceById(id: String): Flow<Place?>
    suspend fun addPlace(place: Place): Result<FirebaseSyncStatus>
    suspend fun updateQueue(
        placeId: String,
        queueLength: Int,
        waitingTime: Int,
        countersOpen: Int,
        remarks: String,
        updatedBy: String
    ): Result<FirebaseSyncStatus>
    suspend fun deletePlace(placeId: String): Result<FirebaseSyncStatus>
    suspend fun isPlaceNameExists(name: String, excludeId: String = ""): Boolean
    suspend fun seedSampleData(): Result<Unit>
    fun getCurrentUser(): Flow<UserProfile?>
    suspend fun loginAnonymous(displayName: String): Result<UserProfile>
    suspend fun loginWithEmail(email: String, name: String): Result<UserProfile>
    suspend fun logout()
    suspend fun resetAllData(): Result<Unit>
}
