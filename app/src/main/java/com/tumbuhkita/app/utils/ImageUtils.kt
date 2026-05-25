package com.tumbuhkita.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

/**
 * ImageUtils.kt
 * Fungsi untuk kompres foto dan ubah ke Base64.
 * Foto disimpan sebagai string di Firestore — GRATIS, tanpa Firebase Storage.
 *
 * Alur:
 * 1. User pilih foto dari galeri (Uri)
 * 2. Foto dikompres jadi maksimal 200x200 pixel
 * 3. Diubah ke Base64 string
 * 4. String disimpan di Firestore field "photoBase64"
 * 5. Saat tampilkan: decode Base64 → Bitmap → tampilkan di ImageView
 */
object ImageUtils {

    // Ukuran maksimal foto yang disimpan (pixel)
    private const val MAX_SIZE = 200

    // Kualitas kompresi JPEG (0-100). 70 = cukup bagus, ukuran kecil
    private const val QUALITY  = 70

    /**
     * Ubah Uri foto yang dipilih user → Base64 string
     * Foto dikompres otomatis agar tidak terlalu besar
     *
     * @param context Context aplikasi
     * @param uri     Uri foto dari galeri
     * @return Base64 string, atau null jika gagal
     */
    fun uriToBase64(context: Context, uri: Uri): String? {
        return try {
            // 1. Buka foto dari Uri
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return null

            // 2. Decode menjadi Bitmap
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            if (originalBitmap == null) return null

            // 3. Hitung ukuran baru (proporsional, max 200x200)
            val (newWidth, newHeight) = calculateNewSize(
                originalBitmap.width,
                originalBitmap.height
            )

            // 4. Scale bitmap ke ukuran baru
            val scaledBitmap = Bitmap.createScaledBitmap(
                originalBitmap, newWidth, newHeight, true
            )
            originalBitmap.recycle() // Bebaskan memori

            // 5. Kompres ke JPEG dan ubah ke ByteArray
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, outputStream)
            scaledBitmap.recycle()

            // 6. Encode ByteArray → Base64 string
            val byteArray = outputStream.toByteArray()
            Base64.encodeToString(byteArray, Base64.DEFAULT)

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Hitung ukuran baru agar foto tidak melebihi MAX_SIZE
     * Mempertahankan rasio aspek asli
     */
    private fun calculateNewSize(width: Int, height: Int): Pair<Int, Int> {
        if (width <= MAX_SIZE && height <= MAX_SIZE) {
            return Pair(width, height)
        }
        return if (width > height) {
            val newWidth  = MAX_SIZE
            val newHeight = (height.toFloat() / width * MAX_SIZE).toInt()
            Pair(newWidth, newHeight)
        } else {
            val newHeight = MAX_SIZE
            val newWidth  = (width.toFloat() / height * MAX_SIZE).toInt()
            Pair(newWidth, newHeight)
        }
    }

    /**
     * Decode Base64 string → Bitmap untuk ditampilkan
     *
     * @param base64 String Base64 yang tersimpan di Firestore
     * @return Bitmap siap tampil, atau null jika gagal
     */
    fun base64ToBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrEmpty()) return null
        return try {
            val byteArray = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Estimasi ukuran Base64 string dalam KB
     * Berguna untuk debug — Firestore limit 1MB per dokumen
     */
    fun estimateSizeKb(base64: String): Int {
        return (base64.length * 3 / 4) / 1024
    }
}