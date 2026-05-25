package com.tumbuhkita.app.utils

/**
 * GrowthResult.kt
 *
 * Data class yang menyimpan hasil lengkap perhitungan status
 * pertumbuhan anak. Digunakan untuk:
 *   - Menampilkan dialog ringkasan sebelum simpan
 *   - Menampilkan detail di halaman riwayat
 *   - Bahan laporan tugas akhir
 */
data class GrowthResult(

    // ── Status keseluruhan ───────────────────────────
    // "Normal" atau "Perlu Perhatian"
    val statusOverall: String,

    // ── Status per indikator ─────────────────────────
    val statusBBU:  String,   // Berat per Usia
    val statusTBU:  String,   // Tinggi per Usia
    val statusBBTB: String,   // Berat per Tinggi

    // ── Z-Score per indikator ────────────────────────
    // Nilai positif = di atas rata-rata
    // Nilai negatif = di bawah rata-rata
    val zScoreBBU:  Double,
    val zScoreTBU:  Double,
    val zScoreBBTB: Double,

    // ── Label kalimat per indikator ──────────────────
    val labelBBU:  String,
    val labelTBU:  String,
    val labelBBTB: String,

    // ── Nilai ideal WHO untuk usia ini ───────────────
    val beratIdeal:  Double,  // kg
    val tinggiIdeal: Double,  // cm

    // ── Selisih dari ideal ───────────────────────────
    // Positif = di atas ideal, negatif = di bawah ideal
    val selisihBerat:  Double,   // kg
    val selisihTinggi: Double    // cm

) {
    companion object {
        /** Buat GrowthResult kosong untuk kasus data tidak valid */
        fun invalid() = GrowthResult(
            statusOverall = GrowthCalculator.STATUS_WARNING,
            statusBBU     = GrowthCalculator.STATUS_WARNING,
            statusTBU     = GrowthCalculator.STATUS_WARNING,
            statusBBTB    = GrowthCalculator.STATUS_WARNING,
            zScoreBBU     = 0.0,
            zScoreTBU     = 0.0,
            zScoreBBTB    = 0.0,
            labelBBU      = "Data tidak valid",
            labelTBU      = "Data tidak valid",
            labelBBTB     = "Data tidak valid",
            beratIdeal    = 0.0,
            tinggiIdeal   = 0.0,
            selisihBerat  = 0.0,
            selisihTinggi = 0.0
        )
    }

    /** Apakah status keseluruhan Normal? */
    val isNormal: Boolean get() = statusOverall == GrowthCalculator.STATUS_NORMAL

    /**
     * Buat ringkasan teks lengkap untuk ditampilkan di dialog
     * Contoh output:
     *
     * ⚖️ Berat Badan per Usia
     *    Berat anak  : 12.0 kg
     *    Berat ideal : 12.2 kg (selisih: -0.2 kg)
     *    Status      : ✅ Normal
     *    Keterangan  : berat badan ideal
     * ...dst
     */
    fun buatRingkasan(beratAnak: Double, tinggiAnak: Double): String {
        val sb = StringBuilder()

        sb.appendLine("⚖️ Berat Badan per Usia (BB/U)")
        sb.appendLine("   Berat anak   : ${"%.1f".format(beratAnak)} kg")
        sb.appendLine("   Berat ideal  : ${"%.1f".format(beratIdeal)} kg")
        val selisihBeratStr = if (selisihBerat >= 0)
            "+${"%.1f".format(selisihBerat)}" else "${"%.1f".format(selisihBerat)}"
        sb.appendLine("   Selisih      : $selisihBeratStr kg")
        sb.appendLine("   Status       : ${if (statusBBU == GrowthCalculator.STATUS_NORMAL) "✅ Normal" else "⚠️ Perlu Perhatian"}")
        sb.appendLine("   Keterangan   : $labelBBU")
        sb.appendLine()

        sb.appendLine("📏 Tinggi Badan per Usia (TB/U)")
        sb.appendLine("   Tinggi anak  : ${"%.1f".format(tinggiAnak)} cm")
        sb.appendLine("   Tinggi ideal : ${"%.1f".format(tinggiIdeal)} cm")
        val selisihTinggiStr = if (selisihTinggi >= 0)
            "+${"%.1f".format(selisihTinggi)}" else "${"%.1f".format(selisihTinggi)}"
        sb.appendLine("   Selisih      : $selisihTinggiStr cm")
        sb.appendLine("   Status       : ${if (statusTBU == GrowthCalculator.STATUS_NORMAL) "✅ Normal" else "⚠️ Perlu Perhatian"}")
        sb.appendLine("   Keterangan   : $labelTBU")
        sb.appendLine()

        sb.appendLine("📐 Berat per Tinggi (BB/TB)")
        sb.appendLine("   Status       : ${if (statusBBTB == GrowthCalculator.STATUS_NORMAL) "✅ Normal" else "⚠️ Perlu Perhatian"}")
        sb.appendLine("   Keterangan   : $labelBBTB")
        sb.appendLine()

        sb.appendLine("─────────────────────────────")
        if (isNormal) {
            sb.appendLine("🎉 Status Keseluruhan: NORMAL")
            sb.appendLine("Pertumbuhan si kecil baik!")
        } else {
            sb.appendLine("⚠️ Status: PERLU PERHATIAN")
            sb.appendLine("Disarankan konsultasi ke")
            sb.appendLine("dokter anak atau Posyandu.")
        }
        sb.appendLine()
        sb.appendLine("*) Bukan diagnosis medis")

        return sb.toString()
    }
}