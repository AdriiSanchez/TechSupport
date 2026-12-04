package com.example.techsupport

import android.app.Activity
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.techsupport.databinding.ActivityNuevaIncidenciaBinding
import java.util.Calendar
import java.util.Locale

class NuevaIncidenciaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNuevaIncidenciaBinding

    private val calendario: Calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNuevaIncidenciaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.aplicarInsets()

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val tipos = TipoIncidencia.entries.map { it.descripcion }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipos)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spTipo.adapter = spinnerAdapter

        mostrarFecha()
        mostrarHora()

        binding.btnFecha.setOnClickListener { elegirFecha() }
        binding.btnHora.setOnClickListener { elegirHora() }
        binding.btnGuardar.setOnClickListener { guardar() }
    }

    private fun elegirFecha() {
        DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                calendario.set(anio, mes, dia)
                mostrarFecha()
            },
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun elegirHora() {
        TimePickerDialog(
            this,
            { _, hora, minuto ->
                calendario.set(Calendar.HOUR_OF_DAY, hora)
                calendario.set(Calendar.MINUTE, minuto)
                mostrarHora()
            },
            calendario.get(Calendar.HOUR_OF_DAY),
            calendario.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun textoFecha(): String = String.format(
        Locale.getDefault(), "%02d/%02d/%04d",
        calendario.get(Calendar.DAY_OF_MONTH),
        calendario.get(Calendar.MONTH) + 1,
        calendario.get(Calendar.YEAR)
    )

    private fun textoHora(): String = String.format(
        Locale.getDefault(), "%02d:%02d",
        calendario.get(Calendar.HOUR_OF_DAY),
        calendario.get(Calendar.MINUTE)
    )

    private fun mostrarFecha() {
        binding.btnFecha.text = "Fecha: ${textoFecha()}"
    }

    private fun mostrarHora() {
        binding.btnHora.text = "Hora: ${textoHora()}"
    }

    private fun guardar() {
        val titulo = binding.etTitulo.text.toString().trim()
        val equipo = binding.etEquipo.text.toString().trim()
        val descripcion = binding.etDescripcion.text.toString().trim()
        val posTipo = binding.spTipo.selectedItemPosition

        binding.tilTitulo.error = if (titulo.isEmpty()) getString(R.string.campo_obligatorio) else null
        binding.tilEquipo.error = if (equipo.isEmpty()) getString(R.string.campo_obligatorio) else null
        binding.tilDescripcion.error =
            if (descripcion.isEmpty()) getString(R.string.campo_obligatorio) else null

        if (titulo.isEmpty() || equipo.isEmpty() || descripcion.isEmpty()) return

        if (posTipo == AdapterView.INVALID_POSITION) {
            Toast.makeText(this, R.string.selecciona_imagen, Toast.LENGTH_SHORT).show()
            return
        }

        val incidencia = Incidencia(
            id = 0L,
            titulo = titulo,
            equipoAula = equipo,
            descripcion = descripcion,
            fecha = textoFecha(),
            hora = textoHora(),
            resuelta = false,
            tipo = TipoIncidencia.entries[posTipo]
        )

        val data = Intent()
        data.putExtra(EXTRA_INCIDENCIA, incidencia)
        setResult(Activity.RESULT_OK, data)
        finish()
    }
}
