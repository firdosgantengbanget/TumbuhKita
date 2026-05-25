package com.tumbuhkita.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.tumbuhkita.app.data.model.Tips
import com.tumbuhkita.app.utils.Constants
import kotlinx.coroutines.tasks.await

class TipsRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val tipsRef   = firestore.collection(Constants.COLLECTION_TIPS)

    /** Ambil semua tips (akan diacak di ViewModel/UI) */
    suspend fun getAllTips(): List<Tips> = try {
        tipsRef.get().await().map { doc ->
            Tips(
                id      = doc.id,
                title   = doc.getString("title")   ?: "",
                content = doc.getString("content") ?: "",
                pdfUrl  = doc.getString("pdfUrl")  ?: ""
            )
        }
    } catch (e: Exception) { emptyList() }

    /** Ambil satu tips berdasarkan ID */
    suspend fun getTipsById(tipsId: String): Tips? = try {
        val doc = tipsRef.document(tipsId).get().await()
        if (doc.exists()) Tips(
            id      = doc.id,
            title   = doc.getString("title")   ?: "",
            content = doc.getString("content") ?: "",
            pdfUrl  = doc.getString("pdfUrl")  ?: ""
        ) else null
    } catch (e: Exception) { null }
}