package com.roommates.cliente

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.roommates.cliente.model.Tarea


class TareaAdapter(
    private var listaTareas: List<Tarea>,
    private var alCambiarEstado: (Tarea, Boolean) -> Unit,
    private var alEliminar: (Tarea) -> Unit
) : RecyclerView.Adapter<TareaAdapter.TareaViewHolder>() {

    class TareaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbCompletada: CheckBox = itemView.findViewById(R.id.cbTareaCompletada)
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTituloTarea)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcionTarea)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminarTarea)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_tarea, parent, false)
        return TareaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = listaTareas[position]
        val estaCompletada = tarea.estado == "COMPLETADA"

        holder.tvTitulo.text = tarea.titulo

        if (tarea.descripcion.isNullOrBlank()) {
            holder.tvDescripcion.visibility = View.GONE
        } else {
            holder.tvDescripcion.visibility = View.VISIBLE
            holder.tvDescripcion.text = tarea.descripcion
        }

        holder.tvTitulo.paintFlags = if (estaCompletada) {
            holder.tvTitulo.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvTitulo.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.cbCompletada.setOnCheckedChangeListener(null)
        holder.cbCompletada.isChecked = estaCompletada

        holder.cbCompletada.setOnCheckedChangeListener { _, isChecked ->
            alCambiarEstado(tarea, isChecked)
        }

        holder.btnEliminar.setOnClickListener { alEliminar(tarea) }
    }

    override fun getItemCount(): Int = listaTareas.size

    fun actualizarLista(nuevaLista: List<Tarea>) {
        listaTareas = nuevaLista
        notifyDataSetChanged()
    }

}