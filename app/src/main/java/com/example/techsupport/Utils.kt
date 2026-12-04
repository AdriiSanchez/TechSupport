package com.example.techsupport

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Build
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

const val EXTRA_INCIDENCIA = "extra_incidencia"

fun Intent.getIncidenciaExtra(): Incidencia? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getSerializableExtra(EXTRA_INCIDENCIA, Incidencia::class.java)
    } else {
        @Suppress("DEPRECATION")
        getSerializableExtra(EXTRA_INCIDENCIA) as? Incidencia
    }

fun TextView.mostrarEstado(resuelta: Boolean) {
    text = context.getString(if (resuelta) R.string.resuelta else R.string.pendiente)
    val color = ContextCompat.getColor(
        context, if (resuelta) R.color.estado_resuelta else R.color.estado_pendiente
    )
    backgroundTintList = ColorStateList.valueOf(color)
}

fun View.aplicarInsets() {
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val barras = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
        )
        v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
        insets
    }
}
