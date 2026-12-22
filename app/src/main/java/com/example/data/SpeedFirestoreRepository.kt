package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SpeedFirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Google бүртгэлээр нэвтэрсний дараа Firestore өгөгдөл хадгалагдана.")
    }

    fun observeUserCalls(uid: String): Flow<List<FirestoreEmergencyCall>> = flow {
        require(uid.isNotBlank()) { "User ID must not be blank" }
        val path = "users/$uid/emergencyCalls"
        emitAll(
            db.collection("users").document(uid).collection("emergencyCalls")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreEmergencyCall::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertUserProfile(
        displayName: String,
        phoneNumber: String,
        organizationId: String = "",
        isDemo: Boolean = true
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().ifBlank { "SPEED Хэрэглэгч" }.take(100)
            val safePhone = phoneNumber.trim().ifBlank { "+97699000000" }.take(24)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updatePayload = mutableMapOf<String, Any?>(
                    "displayName" to safeName,
                    "phoneNumber" to safePhone,
                    "isDemo" to isDemo,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (organizationId.isNotBlank()) {
                    updatePayload["organizationId"] = organizationId.take(64)
                }
                docRef.update(updatePayload.filterValues { it != null }).await()
            } else {
                val createPayload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "phoneNumber" to safePhone,
                    "role" to UserRole.CITIZEN.name,
                    "isDemo" to isDemo,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (organizationId.isNotBlank()) {
                    createPayload["organizationId"] = organizationId.take(64)
                }
                docRef.set(createPayload.filterValues { it != null }).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveEmergencyCall(call: EmergencyCallRecord): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/emergencyCalls/${call.id}"
        return try {
            val uid = requireUserId()
            val docId = call.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "-").take(128)
            val docRef = db.collection("users").document(uid).collection("emergencyCalls").document(docId)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "phoneNumber" to call.phoneNumber.ifBlank { "+97699000000" }.take(24),
                "organizationId" to call.organizationId.take(64),
                "category" to call.category.name,
                "description" to call.description.take(1500),
                "address" to call.address.take(300),
                "latitude" to call.latitude.coerceIn(-90.0, 90.0),
                "longitude" to call.longitude.coerceIn(-180.0, 180.0),
                "locationAccuracy" to call.locationAccuracy.coerceIn(0.0, 50000.0),
                "locationUpdatedAt" to FieldValue.serverTimestamp(),
                "status" to call.status.name,
                "priority" to call.priority.name,
                "assignedTeamId" to call.assignedTeamId?.take(64),
                "isDemo" to call.isDemo,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCallStatus(
        callId: String,
        newStatus: CallStatus,
        assignedTeamId: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/emergencyCalls/$callId"
        return try {
            val uid = requireUserId()
            val docId = callId.replace(Regex("[^a-zA-Z0-9_\\-]"), "-").take(128)
            val docRef = db.collection("users").document(uid).collection("emergencyCalls").document(docId)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "status" to newStatus.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!assignedTeamId.isNullOrBlank()) {
                payload["assignedTeamId"] = assignedTeamId.take(64)
            }
            docRef.update(payload.filterValues { it != null }).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveNotification(notification: SpeedNotification): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/notifications/${notification.id}"
        return try {
            val uid = requireUserId()
            val docId = notification.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "-").take(128)
            val docRef = db.collection("users").document(uid).collection("notifications").document(docId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "callId" to notification.callId.take(128),
                "title" to notification.title.take(160),
                "message" to notification.message.take(600),
                "status" to notification.status,
                "isRead" to notification.isRead,
                "isDemo" to notification.isDemo,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun appendAuditLog(log: SpeedAuditLog): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/auditLogs/${log.id}"
        return try {
            val uid = requireUserId()
            val docId = log.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "-").take(128)
            val docRef = db.collection("users").document(uid).collection("auditLogs").document(docId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "callId" to log.callId.take(128),
                "action" to log.action.take(100),
                "actorName" to log.actorName.take(120),
                "details" to log.details.take(600),
                "isDemo" to log.isDemo,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
