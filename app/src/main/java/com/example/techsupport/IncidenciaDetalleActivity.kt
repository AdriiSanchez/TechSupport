package com.example.techsupport

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.techsupport.databinding.ActivityIncidenciaDetalleBinding

class IncidenciaDetalleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIncidenciaDetalleBinding
    private lateinit var incidencia: Incidencia

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIncidenciaDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.aplicarInsets()

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val recibida = intent.getIncidenciaExtra()
        if (recibida == null) {
            finish()
            return
        }
        incidencia = recibida

        mostrarDatos()

        binding.btnCambiarEstado.setOnClickListener {
            incidencia = incidencia.copy(resuelta = !incidencia.resuelta)
            mostrarEstado()
            val data = Intent()
            data.putExtra(EXTRA_INCIDENCIA, incidencia)
            setResult(Activity.RESULT_OK, data)
        }
    }

    private fun mostrarDatos() {
        binding.tvTitulo.text = incidencia.titulo
        binding.tvEquipo.text = "Equipo / Aula: ${incidencia.equipoAula}"
        binding.tvFecha.text = "Fecha: ${incidencia.fecha}"
        binding.tvHora.text = "Hora: ${incidencia.hora}"
        binding.ivImagen.setImageResource(incidencia.imagen)
        binding.tvDescripcion.text = incidencia.descripcion
        mostrarEstado()
    }

    private fun mostrarEstado() {
        binding.tvEstado.mostrarEstado(incidencia.resuelta)
        binding.btnCambiarEstado.setText(
            if (incidencia.resuelta) R.string.marcar_pendiente else R.string.marcar_resuelta
        )
    }
}
