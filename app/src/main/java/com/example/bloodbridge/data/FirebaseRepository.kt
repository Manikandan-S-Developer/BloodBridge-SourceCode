package com.example.bloodbridge.data

import com.example.bloodbridge.model.BloodRequestData
import com.example.bloodbridge.model.DonorDetails
import com.example.bloodbridge.model.NotificationData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun getCurrentUserId(): String? = auth.currentUser?.uid

    suspend fun saveDonorDetails(details: DonorDetails) {
        val uid = auth.currentUser?.uid ?: throw Exception("User not logged in")
        // Normalize location data
        val normalizedDetails = details.copy(
            location = details.location.trim(),
            address = details.address.trim()
        )
        firestore.collection("donors").document(uid).set(normalizedDetails).await()
    }

    suspend fun getDonorDetails(uid: String): DonorDetails? {
        val snapshot = firestore.collection("donors").document(uid).get().await()
        return snapshot.toObject(DonorDetails::class.java)
    }

    suspend fun submitBloodRequest(request: BloodRequestData): Int {
        // Normalize request location
        val normalizedRequest = request.copy(location = request.location.trim())
        val docRef = firestore.collection("requests").add(normalizedRequest).await()
        var notifiedCount = 0

        try {
            // Find donors in the same location (exact match on trimmed string)
            val donorsSnapshot = firestore.collection("donors")
                .whereEqualTo("location", normalizedRequest.location)
                .get()
                .await()

            if (!donorsSnapshot.isEmpty) {
                val batch = firestore.batch()
                for (document in donorsSnapshot.documents) {
                    val donorId = document.id
                    // Notify everyone except the requester (if they are a donor)
                    if (donorId != auth.currentUser?.uid) {
                        val message = if (normalizedRequest.isSos) {
                            "EMERGENCY: SOS Alert! Blood needed immediately in ${normalizedRequest.location}"
                        } else {
                            "New blood request posted in ${normalizedRequest.location}"
                        }
                        
                        val notification = NotificationData(
                            userId = donorId,
                            message = message,
                            requestId = docRef.id,
                            type = if (normalizedRequest.isSos) "SOS" else "REQUEST",
                            bloodGroup = normalizedRequest.bloodGroup,
                            hospital = normalizedRequest.hospital,
                            location = normalizedRequest.location
                        )
                        
                        val notifRef = firestore.collection("notifications").document()
                        batch.set(notifRef, notification)
                        notifiedCount++
                    }
                }
                batch.commit().await()
            }
        } catch (e: Exception) {
            // Log error but don't fail the request submission
            e.printStackTrace()
        }
        return notifiedCount
    }

    fun getBloodRequests(bloodGroup: String? = null): Flow<List<BloodRequestData>> = callbackFlow {
        val collection = firestore.collection("requests")
        val query = if (!bloodGroup.isNullOrEmpty()) {
            collection.whereEqualTo("bloodGroup", bloodGroup)
        } else {
            collection
        }

        val listener = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val requests = snapshot?.toObjects(BloodRequestData::class.java) ?: emptyList()
                trySend(requests)
            }
        awaitClose { listener.remove() }
    }

    fun getNotifications(): Flow<List<NotificationData>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            awaitClose { }
            return@callbackFlow
        }

        val listener = firestore.collection("notifications")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val notifications = snapshot?.toObjects(NotificationData::class.java) ?: emptyList()
                // Sort by timestamp descending
                trySend(notifications.sortedByDescending { it.timestamp })
            }
        awaitClose { listener.remove() }
    }
}
