package com.tumbuhkita.app.utils

import com.tumbuhkita.app.R

/**
 * AvatarHelper.kt
 *
 * Menentukan gambar avatar default anak berdasarkan
 * jenis kelamin dan usia (dalam bulan).
 *
 * Logika:
 *   1-12 bulan  → gambar usia 1 tahun
 *   13-24 bulan → gambar usia 2 tahun
 *   25-36 bulan → gambar usia 3 tahun
 *   37-48 bulan → gambar usia 4 tahun
 *   49-60 bulan → gambar usia 5 tahun
 */
object AvatarHelper {

    /**
     * Kembalikan resource ID gambar avatar yang sesuai.
     *
     * @param ageMonths usia anak dalam bulan (1-60)
     * @param gender    "Laki-laki" atau "Perempuan"
     * @return resource ID drawable
     */
    fun getAvatarResId(ageMonths: Int, gender: String): Int {
        val isBoy = gender != "Perempuan"

        return when {
            ageMonths <= 12 -> if (isBoy) R.drawable.ic_boy_1yr  else R.drawable.ic_girl_1yr
            ageMonths <= 24 -> if (isBoy) R.drawable.ic_boy_2yr  else R.drawable.ic_girl_2yr
            ageMonths <= 36 -> if (isBoy) R.drawable.ic_boy_3yr  else R.drawable.ic_girl_3yr
            ageMonths <= 48 -> if (isBoy) R.drawable.ic_boy_4yr  else R.drawable.ic_girl_4yr
            else            -> if (isBoy) R.drawable.ic_boy_5yr  else R.drawable.ic_girl_5yr
        }
    }

    /**
     * Kembalikan nama usia untuk ditampilkan di UI.
     * Contoh: 14 → "1 Tahun"
     */
    fun getAgeLabel(ageMonths: Int): String {
        return when {
            ageMonths <= 12 -> "1 Tahun"
            ageMonths <= 24 -> "2 Tahun"
            ageMonths <= 36 -> "3 Tahun"
            ageMonths <= 48 -> "4 Tahun"
            else            -> "5 Tahun"
        }
    }
}