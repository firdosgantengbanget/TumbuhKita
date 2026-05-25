package com.tumbuhkita.app.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.tumbuhkita.app.data.model.Child
import com.tumbuhkita.app.data.model.GrowthRecord
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.GrowthCalculator
import kotlinx.coroutines.tasks.await

class ChildRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val TAG = "ChildRepository"

    private val userId get() = auth.currentUser?.uid ?: ""

    private val childrenRef = firestore.collection(Constants.COLLECTION_CHILDREN)
    private val growthRef   = firestore.collection(Constants.COLLECTION_GROWTH)

    // ===================== CHILD =====================

    suspend fun getChildren(): List<Child> {
        return try {
            if (userId.isEmpty()) return emptyList()

            childrenRef
                .whereEqualTo("userId", userId)
                .get()
                .await()
                .map { doc ->
                    Child(
                        id          = doc.id,
                        userId      = doc.getString("userId") ?: "",
                        name        = doc.getString("name") ?: "",
                        age         = doc.getLong("age")?.toInt() ?: 0,
                        gender      = doc.getString("gender") ?: "Laki-laki", // ✅ tambahan
                        photoBase64 = doc.getString("photoBase64") ?: ""
                    )
                }
        } catch (e: Exception) {
            Log.e(TAG, "getChildren error: ${e.message}")
            emptyList()
        }
    }

    suspend fun addChild(
        name: String,
        ageMonths: Int,
        gender: String
    ): String? {
        return try {
            if (userId.isEmpty()) return null

            val data = hashMapOf(
                "userId" to userId,
                "name" to name,
                "age" to ageMonths,
                "gender" to gender, // ✅ tambahan
                "photoBase64" to ""
            )

            childrenRef.add(data).await().id
        } catch (e: Exception) {
            Log.e(TAG, "addChild error: ${e.message}")
            null
        }
    }

    suspend fun updateChild(
        childId: String,
        name: String,
        ageMonths: Int,
        gender: String
    ): Boolean {
        return try {
            childrenRef.document(childId)
                .update(
                    mapOf(
                        "name" to name,
                        "age" to ageMonths,
                        "gender" to gender // ✅ tambahan
                    )
                )
                .await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "updateChild error: ${e.message}")
            false
        }
    }

    suspend fun updateChildPhoto(childId: String, photoBase64: String): Boolean {
        return try {
            childrenRef.document(childId)
                .update("photoBase64", photoBase64)
                .await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "updateChildPhoto error: ${e.message}")
            false
        }
    }

    suspend fun deleteChild(childId: String): Boolean {
        return try {

            val growthDocs = growthRef
                .whereEqualTo("childId", childId)
                .get()
                .await()

            val batch = firestore.batch()
            growthDocs.forEach { batch.delete(it.reference) }
            batch.commit().await()

            childrenRef.document(childId).delete().await()

            true
        } catch (e: Exception) {
            Log.e(TAG, "deleteChild error: ${e.message}")
            false
        }
    }

    // ===================== GROWTH =====================

    suspend fun getGrowthRecords(childId: String): List<GrowthRecord> {
        return try {
            if (childId.isEmpty()) return emptyList()

            val snapshot = growthRef
                .whereEqualTo("childId", childId)
                .orderBy("date", Query.Direction.DESCENDING)
                .get()
                .await()

            snapshot.map { doc ->
                GrowthRecord(
                    id           = doc.id,
                    childId      = doc.getString("childId") ?: "",
                    date         = doc.getTimestamp("date")
                        ?: com.google.firebase.Timestamp.now(),
                    ageMonths    = doc.getLong("ageMonths")?.toInt() ?: 0,
                    weight       = doc.getDouble("weight") ?: 0.0,
                    height       = doc.getDouble("height") ?: 0.0,
                    status       = doc.getString("status") ?: Constants.STATUS_NORMAL,
                    statusReason = doc.getString("statusReason") ?: "" // ✅ tambahan
                )
            }

        } catch (e: Exception) {
            Log.e(TAG, "getGrowthRecords error: ${e.message}")
            getGrowthRecordsFallback(childId)
        }
    }

    private suspend fun getGrowthRecordsFallback(childId: String): List<GrowthRecord> {
        return try {
            growthRef
                .whereEqualTo("childId", childId)
                .get()
                .await()
                .map { doc ->
                    GrowthRecord(
                        id           = doc.id,
                        childId      = doc.getString("childId") ?: "",
                        date         = doc.getTimestamp("date")
                            ?: com.google.firebase.Timestamp.now(),
                        ageMonths    = doc.getLong("ageMonths")?.toInt() ?: 0,
                        weight       = doc.getDouble("weight") ?: 0.0,
                        height       = doc.getDouble("height") ?: 0.0,
                        status       = doc.getString("status") ?: Constants.STATUS_NORMAL,
                        statusReason = doc.getString("statusReason") ?: ""
                    )
                }
                .sortedByDescending { it.date.seconds }

        } catch (e: Exception) {
            Log.e(TAG, "fallback error: ${e.message}")
            emptyList()
        }
    }

    // ===================== ADD =====================

    suspend fun addGrowthRecord(
        childId: String,
        ageMonths: Int,
        weightKg: Double,
        heightCm: Double
    ): Boolean {
        return try {

            val (status, reason) = GrowthCalculator.calculateStatusWithReason(
                weightKg, heightCm, ageMonths
            )

            val data = hashMapOf(
                "childId"      to childId,
                "date"         to com.google.firebase.Timestamp.now(),
                "ageMonths"    to ageMonths,
                "weight"       to weightKg,
                "height"       to heightCm,
                "status"       to status,
                "statusReason" to reason // ✅ tambahan AI
            )

            growthRef.add(data).await()
            true

        } catch (e: Exception) {
            Log.e(TAG, "addGrowthRecord error: ${e.message}")
            false
        }
    }

    // ===================== UPDATE =====================

    suspend fun updateGrowthRecord(
        recordId: String,
        ageMonths: Int,
        weightKg: Double,
        heightCm: Double
    ): Boolean {
        return try {

            val (status, reason) = GrowthCalculator.calculateStatusWithReason(
                weightKg, heightCm, ageMonths
            )

            growthRef.document(recordId)
                .update(
                    mapOf(
                        "ageMonths"    to ageMonths,
                        "weight"       to weightKg,
                        "height"       to heightCm,
                        "status"       to status,
                        "statusReason" to reason
                    )
                )
                .await()

            true

        } catch (e: Exception) {
            Log.e(TAG, "updateGrowthRecord error: ${e.message}")
            false
        }
    }

    // ===================== DELETE =====================

    suspend fun deleteGrowthRecord(recordId: String): Boolean {
        return try {
            growthRef.document(recordId).delete().await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "deleteGrowthRecord error: ${e.message}")
            false
        }
    }
}