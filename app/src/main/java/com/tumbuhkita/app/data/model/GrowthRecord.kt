package com.tumbuhkita.app.data.model

import com.google.firebase.Timestamp

data class GrowthRecord(
    val id: String = "",
    val childId: String = "",
    val date: Timestamp = Timestamp.now(),
    val ageMonths: Int = 0,
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val status: String = "Normal",
    // Field baru — alasan kenapa Normal atau Perlu Perhatian
    val statusReason: String = ""
)