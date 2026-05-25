package com.tumbuhkita.app.utils

object Constants {
    // Nama koleksi Firestore
    const val COLLECTION_USERS    = "users"
    const val COLLECTION_CHILDREN = "children"
    const val COLLECTION_GROWTH   = "growth"
    const val COLLECTION_TIPS     = "tips"
    const val COLLECTION_MENUS    = "menus"

    // Status pertumbuhan
    const val STATUS_NORMAL  = "Normal"
    const val STATUS_WARNING = "Perlu Perhatian"

    // Kategori menu
    const val CATEGORY_1_2 = "1-2 tahun"
    const val CATEGORY_3_5 = "3-5 tahun"

    // AdMob Test IDs — GANTI dengan ID production sebelum publish!
    const val ADMOB_APP_ID_TEST          = "ca-app-pub-3940256099942544~3347511713"
    const val ADMOB_BANNER_TEST          = "ca-app-pub-3940256099942544/6300978111"
    const val ADMOB_INTERSTITIAL_TEST    = "ca-app-pub-3940256099942544/1033173712"

    // Intent Extra Keys
    const val EXTRA_CHILD_ID   = "childId"
    const val EXTRA_CHILD_NAME = "childName"
    const val EXTRA_RECORD_ID  = "recordId"
    const val EXTRA_MENU_ID    = "menuId"
    const val EXTRA_TIPS_ID    = "tipsId"
}