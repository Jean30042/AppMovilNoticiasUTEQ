package com.example.appmovilnoticiasuteq.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri
import com.example.appmovilnoticiasuteq.R

/** Abre una URL con un Intent (navegador, app de YouTube, visor de PDF…). */
fun abrirEnlace(context: Context, url: String?) {
    if (url.isNullOrBlank()) return
    val intent = Intent(Intent.ACTION_VIEW, url.trim().toUri())
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.sin_navegador, Toast.LENGTH_SHORT).show()
    }
}
