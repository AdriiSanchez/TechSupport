package com.example.techsupport

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.techsupport.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: IncidenciaAdapter
    private val incidencias = mutableListOf<Incidencia>()

    private val nuevaLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val nueva = result.data?.getIncidenciaExtra() ?: return@registerForActivityResult
                val incidencia = nueva.copy(id = siguienteId())
                incidencias.add(0, incidencia)
                adapter.notifyItemInserted(0)
                binding.rvIncidencias.scrollToPosition(0)
                Toast.makeText(this, R.string.incidencia_guardada, Toast.LENGTH_SHORT).show()
            }
        }

    private val detalleLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val actualizada = result.data?.getIncidenciaExtra() ?: return@registerForActivityResult
                val pos = incidencias.indexOfFirst { it.id == actualizada.id }
                if (pos != -1) {
                    incidencias[pos] = actualizada
                    adapter.notifyItemChanged(pos)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.main.aplicarInsets()

        setSupportActionBar(binding.toolbar)

        cargarDatosEjemplo()

        adapter = IncidenciaAdapter(incidencias) { incidencia ->
            val intent = Intent(this, IncidenciaDetalleActivity::class.java)
            intent.putExtra(EXTRA_INCIDENCIA, incidencia)
            detalleLauncher.launch(intent)
        }
        binding.rvIncidencias.layoutManager = LinearLayoutManager(this)
        binding.rvIncidencias.adapter = adapter

        binding.swipeRefresh.setColorSchemeResources(R.color.tech_primary)
        binding.swipeRefresh.setOnRefreshListener { actualizarListado() }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_nueva -> {
                nuevaLauncher.launch(Intent(this, NuevaIncidenciaActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun actualizarListado() {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val ordenadas = incidencias.sortedWith(
            compareBy<Incidencia> { it.resuelta }
                .thenByDescending { formato.parse("${it.fecha} ${it.hora}")?.time ?: 0L }
        )
        incidencias.clear()
        incidencias.addAll(ordenadas)
        adapter.notifyDataSetChanged()
        binding.swipeRefresh.isRefreshing = false
    }

    private fun siguienteId(): Long = (incidencias.maxOfOrNull { it.id } ?: 0L) + 1

    private fun cargarDatosEjemplo() {
        incidencias.addAll(
            listOf(
                Incidencia(
                    id = 1L,
                    titulo = "Proyector sin imagen",
                    equipoAula = "Aula 12",
                    descripcion = "El proyector no muestra señal desde el portátil del docente.",
                    fecha = "27/11/2026",
                    hora = "10:35",
                    resuelta = false,
                    tipo = TipoIncidencia.PROYECTOR
                ),
                Incidencia(
                    id = 2L,
                    titulo = "Wi-Fi intermitente",
                    equipoAula = "Laboratorio A",
                    descripcion = "La conexión inalámbrica se cae cada pocos minutos.",
                    fecha = "26/11/2026",
                    hora = "12:10",
                    resuelta = true,
                    tipo = TipoIncidencia.CONEXION
                ),
                Incidencia(
                    id = 3L,
                    titulo = "Impresora atascada",
                    equipoAula = "Sala de profesores",
                    descripcion = "La impresora muestra error de papel atascado.",
                    fecha = "25/11/2026",
                    hora = "09:15",
                    resuelta = false,
                    tipo = TipoIncidencia.IMPRESORA
                ),
                Incidencia(
                    id = 4L,
                    titulo = "Pizarra digital no responde",
                    equipoAula = "Aula 5",
                    descripcion = "El tacto no responde en la zona inferior de la pizarra.",
                    fecha = "24/11/2026",
                    hora = "16:40",
                    resuelta = true,
                    tipo = TipoIncidencia.PANTALLA_DIGITAL
                ),
                Incidencia(
                    id = 5L,
                    titulo = "Windows no inicia",
                    equipoAula = "Aula 3",
                    descripcion = "El equipo se queda en la pantalla de arranque de Windows.",
                    fecha = "23/11/2026",
                    hora = "11:20",
                    resuelta = false,
                    tipo = TipoIncidencia.SOFTWARE
                ),
                Incidencia(
                    id = 6L,
                    titulo = "Ratón sin respuesta",
                    equipoAula = "Aula 8",
                    descripcion = "El ratón inalámbrico no mueve el cursor.",
                    fecha = "22/11/2026",
                    hora = "09:05",
                    resuelta = false,
                    tipo = TipoIncidencia.PERIFERICO
                ),
                Incidencia(
                    id = 7L,
                    titulo = "Monitor sin imagen",
                    equipoAula = "Laboratorio B",
                    descripcion = "El monitor permanece en negro aunque el equipo está encendido.",
                    fecha = "21/11/2026",
                    hora = "13:45",
                    resuelta = true,
                    tipo = TipoIncidencia.MONITOR
                )
            )
        )
    }
}
