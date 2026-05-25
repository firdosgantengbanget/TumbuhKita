package com.tumbuhkita.app.utils

/**
 * GrowthCalculator FINAL++
 *
 * Kombinasi:
 * ✅ Simple (cepat untuk DB)
 * ✅ WHO Z-Score (lebih akurat)
 * ✅ Reasoning (penjelasan manusiawi)
 *
 * Mode:
 * 1. calculateStatus() → simpan ke DB
 * 2. calculateDetail() → tampilan detail
 * 3. calculateStatusWithReason() → status + alasan
 *
 * ⚠️ BUKAN alat medis
 */
object GrowthCalculator {

    const val STATUS_NORMAL  = "Normal"
    const val STATUS_WARNING = "Perlu Perhatian"

    private const val Z_MIN = -2.0
    private const val Z_MAX = 2.0

    // =====================================================
    // 🔥 MODE SIMPLE (UNTUK DATABASE)
    // =====================================================
    fun calculateStatus(
        weightKg: Double,
        heightCm: Double,
        ageMonths: Int
    ): String {

        if (weightKg <= 0 || heightCm <= 0 || ageMonths <= 0) {
            return STATUS_WARNING
        }

        val zBBU  = hitungZScoreBBU(weightKg, ageMonths)
        val zTBU  = hitungZScoreTBU(heightCm, ageMonths)
        val zBBTB = hitungZScoreBBTB(weightKg, heightCm)

        val normal = zBBU in Z_MIN..Z_MAX &&
                zTBU in Z_MIN..Z_MAX &&
                zBBTB in Z_MIN..Z_MAX

        return if (normal) STATUS_NORMAL else STATUS_WARNING
    }

    // =====================================================
    // 🧠 MODE DETAIL (UNTUK UI)
    // =====================================================
    fun calculateDetail(
        weightKg: Double,
        heightCm: Double,
        ageMonths: Int
    ): GrowthResult {

        if (weightKg <= 0 || heightCm <= 0 || ageMonths <= 0) {
            return GrowthResult.invalid()
        }

        val zBBU  = hitungZScoreBBU(weightKg, ageMonths)
        val zTBU  = hitungZScoreTBU(heightCm, ageMonths)
        val zBBTB = hitungZScoreBBTB(weightKg, heightCm)

        val statusBBU  = if (zBBU  in Z_MIN..Z_MAX) STATUS_NORMAL else STATUS_WARNING
        val statusTBU  = if (zTBU  in Z_MIN..Z_MAX) STATUS_NORMAL else STATUS_WARNING
        val statusBBTB = if (zBBTB in Z_MIN..Z_MAX) STATUS_NORMAL else STATUS_WARNING

        val overall = if (
            statusBBU == STATUS_NORMAL &&
            statusTBU == STATUS_NORMAL &&
            statusBBTB == STATUS_NORMAL
        ) STATUS_NORMAL else STATUS_WARNING

        val beratIdeal  = getBeratIdeal(ageMonths)
        val tinggiIdeal = getTinggiIdeal(ageMonths)

        return GrowthResult(
            statusOverall = overall,
            statusBBU = statusBBU,
            statusTBU = statusTBU,
            statusBBTB = statusBBTB,
            zScoreBBU = zBBU,
            zScoreTBU = zTBU,
            zScoreBBTB = zBBTB,
            labelBBU = labelZ(zBBU, "berat"),
            labelTBU = labelZ(zTBU, "tinggi"),
            labelBBTB = labelZ(zBBTB, "proporsi"),
            beratIdeal = beratIdeal,
            tinggiIdeal = tinggiIdeal,
            selisihBerat = weightKg - beratIdeal,
            selisihTinggi = heightCm - tinggiIdeal
        )
    }

    // =====================================================
    // 🧾 MODE + ALASAN (🔥 FITUR BARU)
    // =====================================================
    fun calculateStatusWithReason(
        weightKg: Double,
        heightCm: Double,
        ageMonths: Int
    ): Pair<String, String> {

        val status = calculateStatus(weightKg, heightCm, ageMonths)
        val reason = buildStatusReason(weightKg, heightCm, ageMonths)

        return Pair(status, reason)
    }

    fun buildStatusReason(
        weightKg: Double,
        heightCm: Double,
        ageMonths: Int
    ): String {

        if (weightKg <= 0 || heightCm <= 0 || ageMonths <= 0) {
            return "Data tidak valid"
        }

        val zBBU  = hitungZScoreBBU(weightKg, ageMonths)
        val zTBU  = hitungZScoreTBU(heightCm, ageMonths)
        val zBBTB = hitungZScoreBBTB(weightKg, heightCm)

        val masalah = mutableListOf<String>()

        // BB/U
        when {
            zBBU < -3 -> masalah.add("berat badan sangat kurang (gizi buruk)")
            zBBU < -2 -> masalah.add("berat badan kurang dari standar")
            zBBU >  3 -> masalah.add("berat badan jauh di atas rata-rata")
            zBBU >  2 -> masalah.add("berat badan di atas rata-rata")
        }

        // TB/U
        when {
            zTBU < -3 -> masalah.add("tinggi sangat kurang (stunting berat)")
            zTBU < -2 -> masalah.add("tinggi di bawah rata-rata (indikasi stunting)")
            zTBU >  3 -> masalah.add("tinggi jauh di atas rata-rata")
            zTBU >  2 -> masalah.add("tinggi di atas rata-rata")
        }

        // BB/TB
        when {
            zBBTB < -3 -> masalah.add("tubuh sangat kurus dibanding tinggi")
            zBBTB < -2 -> masalah.add("tubuh kurus (wasting)")
            zBBTB >  3 -> masalah.add("berat sangat berlebih (obesitas)")
            zBBTB >  2 -> masalah.add("berat berlebih (overweight)")
        }

        return if (masalah.isEmpty()) {
            "Pertumbuhan sesuai standar WHO. Anak berkembang dengan baik 🎉"
        } else {
            val daftar = masalah.joinToString("; ")
            "Ditemukan: $daftar. Disarankan konsultasi ke dokter atau Posyandu."
        }
    }

    // =====================================================
    // 📊 Z-SCORE
    // =====================================================
    private fun hitungZScoreBBU(weight: Double, age: Int): Double {
        val (median, sd) = tabelBBU(age)
        return if (sd == 0.0) 0.0 else (weight - median) / sd
    }

    private fun hitungZScoreTBU(height: Double, age: Int): Double {
        val (median, sd) = tabelTBU(age)
        return if (sd == 0.0) 0.0 else (height - median) / sd
    }

    private fun hitungZScoreBBTB(weight: Double, heightCm: Double): Double {
        val h = heightCm / 100.0
        if (h == 0.0) return 0.0

        val bmi = weight / (h * h)
        return (bmi - 16.0) / 1.0
    }

    // =====================================================
    // 📈 TABEL (RINGAN)
    // =====================================================
    private fun tabelBBU(m: Int): Pair<Double, Double> = when (m) {
        in 1..12  -> Pair(9.0, 1.0)
        in 13..24 -> Pair(12.0, 1.3)
        in 25..36 -> Pair(14.0, 1.5)
        in 37..48 -> Pair(16.0, 1.7)
        in 49..60 -> Pair(18.0, 2.0)
        else -> Pair(12.0, 1.3)
    }

    private fun tabelTBU(m: Int): Pair<Double, Double> = when (m) {
        in 1..12  -> Pair(74.0, 2.5)
        in 13..24 -> Pair(87.0, 3.0)
        in 25..36 -> Pair(96.0, 3.4)
        in 37..48 -> Pair(103.0, 3.7)
        in 49..60 -> Pair(110.0, 4.0)
        else -> Pair(87.0, 3.0)
    }

    // =====================================================
    // 🎯 HELPER
    // =====================================================
    fun getBeratIdeal(age: Int): Double = tabelBBU(age).first
    fun getTinggiIdeal(age: Int): Double = tabelTBU(age).first

    private fun labelZ(z: Double, jenis: String): String {
        return when {
            z < -3 -> "Sangat kurang $jenis"
            z < -2 -> "Kurang $jenis ⚠️"
            z < -1 -> "Sedikit kurang"
            z <= 1 -> "Ideal ✅"
            z <= 2 -> "Sedikit lebih"
            else   -> "Berlebih ⚠️"
        }
    }

    fun formatAge(months: Int): String {
        val tahun = months / 12
        val bulan = months % 12
        return when {
            tahun == 0 -> "$bulan bulan"
            bulan == 0 -> "$tahun tahun"
            else -> "$tahun tahun $bulan bulan"
        }
    }
}