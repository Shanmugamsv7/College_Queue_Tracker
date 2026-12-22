package com.example.collegequeue.data.firebase

import android.content.Context
import android.util.Log
import com.example.collegequeue.data.model.Place
import com.example.collegequeue.data.model.UserProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

enum class FirebaseSyncStatus {
    SUCCESS,
    LOCAL_ONLY,
    FAILED
}

class FirebaseService(context: Context) {

    private val tag = "FirebaseService"

    var isFirebaseInitialized: Boolean = false
        private set

    private var auth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null

    init {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            auth = FirebaseAuth.getInstance()
            firestore = FirebaseFirestore.getInstance()
            isFirebaseInitialized = true
            Log.d(tag, "Firebase initialized successfully with project: ${FirebaseApp.getInstance().options.projectId}")
        } catch (t: Throwable) {
            Log.w(tag, "Firebase initialization skipped or configuration is placeholder: ${t.message}")
            isFirebaseInitialized = false
        }
    }

    fun isAvailable(): Boolean = isFirebaseInitialized && auth != null && firestore != null

    fun getCurrentFirebaseUser(): FirebaseUser? {
        return if (isAvailable()) auth?.currentUser else null
    }

    suspend fun signInAnonymously(): FirebaseUser? {
        if (!isAvailable()) {
            Log.w(tag, "signInAnonymously: Firebase unavailable.")
            return null
        }
        return try {
            val result = withTimeoutOrNull(5000) {
                auth?.signInAnonymously()?.await()
            }
            val user = result?.user
            Log.d(tag, "Anonymous Sign In Success: UID=${user?.uid}")
            user
        } catch (e: Exception) {
            Log.e(tag, "Anonymous Auth failed: ${e.message}", e)
            null
        }
    }

    suspend fun signInWithEmail(email: String, name: String): UserProfile? {
        if (!isAvailable()) {
            Log.w(tag, "signInWithEmail: Firebase unavailable.")
            return null
        }
        return try {
            val user = auth?.currentUser
            val userId = user?.uid ?: "user_${System.currentTimeMillis()}"
            val profile = UserProfile(
                userId = userId,
                name = name.ifBlank { email.substringBefore("@") },
                email = email,
                contributionCount = 0,
                createdAt = System.currentTimeMillis(),
                isAnonymous = false
            )
            saveUserProfile(profile)
            Log.d(tag, "Email Sign In Success: Email=$email, UID=$userId")
            profile
        } catch (e: Exception) {
            Log.e(tag, "Email Auth failed: ${e.message}", e)
            null
        }
    }

    fun signOut() {
        if (isAvailable()) {
            try {
                auth?.signOut()
                Log.d(tag, "Signed out from Firebase Auth.")
            } catch (e: Exception) {
                Log.e(tag, "Sign out error: ${e.message}", e)
            }
        }
    }

    fun getPlacesFlow(): Flow<List<Place>> = callbackFlow {
        if (!isAvailable()) {
            Log.w(tag, "getPlacesFlow: Firebase unavailable.")
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        Log.d(tag, "Subscribing to real-time Firestore updates on 'places' collection...")
        val listener = firestore?.collection("places")
            ?.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(tag, "Firestore snapshot listener error: ${error.message}", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val places = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        doc.toObject(Place::class.java)?.copy(id = doc.id)
                    } catch (e: Exception) {
                        Log.e(tag, "Error parsing Place document ${doc.id}: ${e.message}")
                        null
                    }
                } ?: emptyList()

                Log.d(tag, "Received ${places.size} places from Firestore real-time listener.")
                trySend(places)
            }

        awaitClose {
            Log.d(tag, "Removing Firestore places snapshot listener.")
            listener?.remove()
        }
    }

    suspend fun addPlace(place: Place): FirebaseSyncStatus {
        if (!isAvailable()) {
            Log.w(tag, "addPlace: Firebase unavailable.")
            return FirebaseSyncStatus.LOCAL_ONLY
        }
        return try {
            val result = withTimeoutOrNull(5000) {
                firestore?.collection("places")
                    ?.document(place.id)
                    ?.set(place, SetOptions.merge())
                    ?.await()
                true
            }
            if (result == true) {
                Log.d(tag, "Firestore addPlace SUCCESS: Document ID=${place.id}")
                FirebaseSyncStatus.SUCCESS
            } else {
                Log.w(tag, "Firestore addPlace TIMEOUT (5s) for Document ID=${place.id}")
                FirebaseSyncStatus.LOCAL_ONLY
            }
        } catch (e: Exception) {
            Log.e(tag, "Firestore addPlace FAILED for ${place.id}: ${e.message}", e)
            FirebaseSyncStatus.LOCAL_ONLY
        }
    }

    suspend fun updateQueue(
        placeId: String,
        queueLength: Int,
        waitingTime: Int,
        countersOpen: Int,
        status: String,
        remarks: String,
        updatedBy: String,
        updatedAt: Long
    ): FirebaseSyncStatus {
        if (!isAvailable()) {
            Log.w(tag, "updateQueue: Firebase unavailable.")
            return FirebaseSyncStatus.LOCAL_ONLY
        }
        return try {
            val updates = mapOf(
                "queueLength" to queueLength,
                "waitingTime" to waitingTime,
                "countersOpen" to countersOpen,
                "status" to status,
                "remarks" to remarks,
                "updatedBy" to updatedBy,
                "updatedAt" to updatedAt
            )
            val result = withTimeoutOrNull(5000) {
                firestore?.collection("places")
                    ?.document(placeId)
                    ?.update(updates)
                    ?.await()
                true
            }
            if (result == true) {
                Log.d(tag, "Firestore updateQueue SUCCESS: Document ID=$placeId, queueLength=$queueLength")
                FirebaseSyncStatus.SUCCESS
            } else {
                Log.w(tag, "Firestore updateQueue TIMEOUT (5s) for Document ID=$placeId")
                FirebaseSyncStatus.LOCAL_ONLY
            }
        } catch (e: Exception) {
            Log.e(tag, "Firestore updateQueue FAILED for $placeId: ${e.message}", e)
            FirebaseSyncStatus.LOCAL_ONLY
        }
    }

    suspend fun deletePlace(placeId: String): FirebaseSyncStatus {
        if (!isAvailable()) {
            Log.w(tag, "deletePlace: Firebase unavailable.")
            return FirebaseSyncStatus.LOCAL_ONLY
        }
        return try {
            val result = withTimeoutOrNull(5000) {
                firestore?.collection("places")
                    ?.document(placeId)
                    ?.delete()
                    ?.await()
                true
            }
            if (result == true) {
                Log.d(tag, "Firestore deletePlace SUCCESS: Document ID=$placeId")
                FirebaseSyncStatus.SUCCESS
            } else {
                Log.w(tag, "Firestore deletePlace TIMEOUT (5s) for Document ID=$placeId")
                FirebaseSyncStatus.LOCAL_ONLY
            }
        } catch (e: Exception) {
            Log.e(tag, "Firestore deletePlace FAILED for $placeId: ${e.message}", e)
            FirebaseSyncStatus.LOCAL_ONLY
        }
    }

    suspend fun saveUserProfile(profile: UserProfile): FirebaseSyncStatus {
        if (!isAvailable()) {
            Log.w(tag, "saveUserProfile: Firebase unavailable.")
            return FirebaseSyncStatus.LOCAL_ONLY
        }
        return try {
            val result = withTimeoutOrNull(5000) {
                firestore?.collection("users")
                    ?.document(profile.userId)
                    ?.set(profile, SetOptions.merge())
                    ?.await()
                true
            }
            if (result == true) {
                Log.d(tag, "Firestore saveUserProfile SUCCESS: User ID=${profile.userId}")
                FirebaseSyncStatus.SUCCESS
            } else {
                Log.w(tag, "Firestore saveUserProfile TIMEOUT (5s) for User ID=${profile.userId}")
                FirebaseSyncStatus.LOCAL_ONLY
            }
        } catch (e: Exception) {
            Log.e(tag, "Firestore saveUserProfile FAILED for ${profile.userId}: ${e.message}", e)
            FirebaseSyncStatus.LOCAL_ONLY
        }
    }
}
