package com.tumbuhkita.app.utils

import android.content.Context
import android.view.View
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar

// Tampilkan Toast singkat
fun Context.showToast(msg: String) =
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

// Tampilkan Snackbar
fun View.showSnackbar(msg: String) =
    Snackbar.make(this, msg, Snackbar.LENGTH_SHORT).show()

// Visibilitas shortcut
fun View.show()      { visibility = View.VISIBLE   }
fun View.hide()      { visibility = View.GONE       }
fun View.invisible() { visibility = View.INVISIBLE  }