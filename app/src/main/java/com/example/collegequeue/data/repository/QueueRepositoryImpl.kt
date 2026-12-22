package com.example.collegequeue.data.repository

import android.content.Context
import android.util.Log
import com.example.collegequeue.data.firebase.FirebaseService
import com.example.collegequeue.data.firebase.FirebaseSyncStatus
import com.example.collegequeue.data.local.PlaceDao
import com.example.collegequeue.data.local.PlaceEntity
import com.example.collegequeue.data.local.UserDao
import com.example.collegequeue.data.local.UserEntity
import com.example.collegequeue.data.model.Place
import com.example.collegequeue.data.model.UserProfile
import com.example.collegequeue.utils.QueueUtils
import com.example.collegequeue.utils.SampleData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class QueueRepositoryImpl(
    private val placeDao: PlaceDao,
    private val userDao: UserDao,
    context: Context
) : QueueRepository {

    private val tag = "QueueRepositoryImpl"
    private val firebaseService = FirebaseService(context)

    init {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Seed sample data into Room if empty
                val currentPlaces = placeDao.getAllPlaces().firstOrNull()
                if (currentPlaces.isNullOrEmpty()) {
                    seedSampleDataInternal()
                }

                // Seed default user if none exists
                val currentUser = userDao.getUser().firstOrNull()
                if (currentUser == null) {
                    val defaultUser = UserProfile(
                        userId = "student_${UUID.randomUUID().toString().take(8)}",
                        name = "College Student",
                        email = "student@college.edu",
                        contributionCount = 0,
                        createdAt = System.currentTimeMillis(),
                        isAnonymous = true
                    )
                    userDao.insertOrUpdateUser(UserEntity.fromUserProfile(defaultUser))
                }

                // Listen to real-time Firestore updates and sync into Room DB for cross-device sync
                if (firebaseService.isAvailable()) {
                    firebaseService.getPlacesFlow().collect { places ->
                        if (places.isNotEmpty()) {
                            Log.d(tag, "Received ${places.size} live updates from Firestore. Syncing to Room DB...")
                            placeDao.insertPlaces(places.map { PlaceEntity.fromPlace(it) })
                        }
                    }
                }
            } catch (t: Throwable) {
                Log.w(tag, "Realtime sync or init exception: ${t.message}")
            }
        }
    }

    override fun getPlaces(): Flow<List<Place>> {
        return placeDao.getAllPlaces().map { entities ->
            entities.map { it.toPlace() }
        }
    }

    override fun getPlaceById(id: String): Flow<Place?> {
        return placeDao.getPlaceById(id).map { it?.toPlace() }
    }

    override suspend fun addPlace(place: Place): Result<FirebaseSyncStatus> = withContext(Dispatchers.IO) {
        try {
            if (isPlaceNameExists(place.name, place.id)) {
                return@withContext Result.failure(IllegalArgumentException("A place named '${place.name}' already exists."))
            }

            // Save to local Room DB immediately
            placeDao.insertPlace(PlaceEntity.fromPlace(place))

            // Sync to Firebase
            val syncStatus = if (firebaseService.isAvailable()) {
                firebaseService.addPlace(place)
            } else {
                FirebaseSyncStatus.LOCAL_ONLY
            }

            // Increment contribution
            val currentUser = userDao.getUser().firstOrNull()
            currentUser?.let { user ->
                userDao.incrementContribution(user.userId)
            }

            Result.success(syncStatus)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateQueue(
        placeId: String,
        queueLength: Int,
        waitingTime: Int,
        countersOpen: Int,
        remarks: String,
        updatedBy: String
    ): Result<FirebaseSyncStatus> = withContext(Dispatchers.IO) {
        try {
            if (queueLength < 0) {
                return@withContext Result.failure(IllegalArgumentException("Queue length cannot be negative."))
            }
            if (countersOpen < 1) {
                return@withContext Result.failure(IllegalArgumentException("Counters open must be at least 1."))
            }

            val existingPlaceEntity = placeDao.getPlaceByIdDirect(placeId)
                ?: return@withContext Result.failure(IllegalStateException("Place not found."))

            val existingPlace = existingPlaceEntity.toPlace()
            val calculatedStatus = QueueUtils.calculateQueueStatus(queueLength).label
            val calculatedWaitTime = if (waitingTime > 0) waitingTime else QueueUtils.calculateWaitingTime(
                queueLength,
                existingPlace.averageServiceTime,
                countersOpen
            )
            val now = System.currentTimeMillis()

            val updatedPlace = existingPlace.copy(
                queueLength = queueLength,
                waitingTime = calculatedWaitTime,
                countersOpen = countersOpen,
                status = calculatedStatus,
                remarks = remarks.ifBlank { existingPlace.remarks },
                updatedBy = updatedBy.ifBlank { existingPlace.updatedBy },
                updatedAt = now
            )

            // 1. Save to local Room DB immediately (instant local UI update)
            placeDao.insertPlace(PlaceEntity.fromPlace(updatedPlace))

            // 2. Sync to Firebase Cloud
            val syncStatus = if (firebaseService.isAvailable()) {
                firebaseService.updateQueue(
                    placeId = placeId,
                    queueLength = queueLength,
                    waitingTime = calculatedWaitTime,
                    countersOpen = countersOpen,
                    status = calculatedStatus,
                    remarks = remarks,
                    updatedBy = updatedBy,
                    updatedAt = now
                )
            } else {
                FirebaseSyncStatus.LOCAL_ONLY
            }

            // 3. Increment contribution
            val currentUser = userDao.getUser().firstOrNull()
            currentUser?.let { user ->
                userDao.incrementContribution(user.userId)
            }

            Result.success(syncStatus)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deletePlace(placeId: String): Result<FirebaseSyncStatus> = withContext(Dispatchers.IO) {
        try {
            placeDao.deletePlace(placeId)
            val syncStatus = if (firebaseService.isAvailable()) {
                firebaseService.deletePlace(placeId)
            } else {
                FirebaseSyncStatus.LOCAL_ONLY
            }
            Result.success(syncStatus)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isPlaceNameExists(name: String, excludeId: String): Boolean = withContext(Dispatchers.IO) {
        placeDao.countPlacesByName(name.trim(), excludeId) > 0
    }

    override suspend fun seedSampleData(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            seedSampleDataInternal()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun seedSampleDataInternal() {
        val samplePlaces = SampleData.getSamplePlaces()
        val entities = samplePlaces.map { PlaceEntity.fromPlace(it) }
        placeDao.insertPlaces(entities)

        if (firebaseService.isAvailable()) {
            samplePlaces.forEach { place ->
                firebaseService.addPlace(place)
            }
        }
    }

    override fun getCurrentUser(): Flow<UserProfile?> {
        return userDao.getUser().map { it?.toUserProfile() }
    }

    override suspend fun loginAnonymous(displayName: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        try {
            val name = displayName.ifBlank { "Anonymous Student" }
            val userId = "anon_${UUID.randomUUID().toString().take(8)}"
            val profile = UserProfile(
                userId = userId,
                name = name,
                email = "",
                contributionCount = 0,
                createdAt = System.currentTimeMillis(),
                isAnonymous = true
            )

            if (firebaseService.isAvailable()) {
                firebaseService.signInAnonymously()
                firebaseService.saveUserProfile(profile)
            }

            userDao.insertOrUpdateUser(UserEntity.fromUserProfile(profile))
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loginWithEmail(email: String, name: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        try {
            val displayName = name.ifBlank { email.substringBefore("@") }
            val userId = "user_${UUID.randomUUID().toString().take(8)}"
            val profile = UserProfile(
                userId = userId,
                name = displayName,
                email = email,
                contributionCount = 0,
                createdAt = System.currentTimeMillis(),
                isAnonymous = false
            )

            if (firebaseService.isAvailable()) {
                firebaseService.signInWithEmail(email, displayName)
            }

            userDao.insertOrUpdateUser(UserEntity.fromUserProfile(profile))
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Unit = withContext(Dispatchers.IO) {
        if (firebaseService.isAvailable()) {
            firebaseService.signOut()
        }
        val anonProfile = UserProfile(
            userId = "anon_${UUID.randomUUID().toString().take(8)}",
            name = "Guest Student",
            email = "",
            contributionCount = 0,
            createdAt = System.currentTimeMillis(),
            isAnonymous = true
        )
        userDao.insertOrUpdateUser(UserEntity.fromUserProfile(anonProfile))
    }

    override suspend fun resetAllData(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            placeDao.deleteAll()
            seedSampleDataInternal()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
