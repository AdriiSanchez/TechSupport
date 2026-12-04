package com.example.techsupport

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.techsupport.databinding.ItemIncidenciaBinding

class IncidenciaAdapter(
    private val incidencias: List<Incidencia>,
    private val onClick: (Incidencia) -> Unit
) : RecyclerView.Adapter<IncidenciaAdapter.IncidenciaViewHolder>() {

    inner class IncidenciaViewHolder(private val binding: ItemIncidenciaBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(incidencia: Incidencia) {
            binding.ivImagen.setImageResource(incidencia.imagen)
            binding.tvTitulo.text = incidencia.titulo
            binding.tvEquipo.text = incidencia.equipoAula
            binding.tvFechaHora.text = "${incidencia.fecha} · ${incidencia.hora}"
            binding.tvEstado.mostrarEstado(incidencia.resuelta)
            binding.root.setOnClickListener { onClick(incidencia) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncidenciaViewHolder {
        val binding = ItemIncidenciaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return IncidenciaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: IncidenciaViewHolder, position: Int) {
        holder.bind(incidencias[position])
    }

    override fun getItemCount(): Int = incidencias.size
}
