package com.example.appmovilnoticiasuteq.util

import android.content.Context
import android.graphics.Color

private val MESES = listOf(
    "enero", "febrero", "marzo", "abril", "mayo", "junio",
    "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
)

/** "2026-08-06" -> "6 de agosto de 2026" */
fun fechaLarga(fechaIso: String?): String {
    if (fechaIso.isNullOrBlank()) return ""
    val partes = fechaIso.split("-")
    if (partes.size < 3) return fechaIso
    val anio = partes[0].toIntOrNull() ?: return fechaIso
    val mes = partes[1].toIntOrNull() ?: return fechaIso
    val dia = partes[2].take(2).toIntOrNull() ?: return fechaIso
    if (mes !in 1..12) return fechaIso
    return "$dia de ${MESES[mes - 1]} de $anio"
}

/** 10 -> "Octubre" */
fun nombreMes(mes: Int?): String =
    if (mes != null && mes in 1..12) MESES[mes - 1].replaceFirstChar { it.uppercase() } else ""

/** Convierte dp a píxeles. */
fun Context.dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()

/** true si el color es claro (para elegir texto oscuro encima). */
fun esColorClaro(color: Int): Boolean {
    val lum = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255
    return lum > 0.65
}
