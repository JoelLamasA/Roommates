package com.roommates.cliente

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.roommates.cliente.model.ListaCompra

class ListaCompraAdapter(

    private var listaProductos: List<ListaCompra>,
    private var alCambiarEstado: (ListaCompra, Boolean) -> Unit,
    private var alEliminar: (ListaCompra) -> Unit
) : RecyclerView.Adapter<ListaCompraAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cbComprado: CheckBox = itemView.findViewById(R.id.cbProductoComprado)
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombreProducto)
        val tvCantidad: TextView = itemView.findViewById(R.id.tvCantidadProducto)
        val btnEliminar: ImageButton = itemView.findViewById(R.id.btnEliminarProducto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_lista_compra, parent, false)
        return ProductoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = listaProductos[position]

        holder.tvNombre.text = producto.nombre

        if (producto.cantidad.isNullOrBlank()) {
            holder.tvCantidad.visibility = View.GONE
        } else {
            holder.tvCantidad.visibility = View.VISIBLE
            holder.tvCantidad.text = producto.cantidad
        }

        aplicarEstiloComprado(holder, producto.comprado)

        holder.cbComprado.setOnCheckedChangeListener(null)
        holder.cbComprado.isChecked = producto.comprado

        holder.cbComprado.setOnCheckedChangeListener { _, isChecked ->
            aplicarEstiloComprado(holder, isChecked)
            alCambiarEstado(producto, isChecked)
        }

        holder.btnEliminar.setOnClickListener { alEliminar(producto) }
    }

    private fun aplicarEstiloComprado(holder: ProductoViewHolder, comprado: Boolean){

        if (comprado) {
            holder.tvNombre.paintFlags = holder.tvNombre.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvCantidad.paintFlags = holder.tvCantidad.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            holder.tvNombre.setTextColor(Color.parseColor("#888888"))
            holder.tvCantidad.setTextColor(Color.parseColor("#888888"))
        }
        else {
            holder.tvNombre.paintFlags = holder.tvNombre.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvCantidad.paintFlags = holder.tvCantidad.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            holder.tvNombre.setTextColor(Color.BLACK)
            holder.tvCantidad.setTextColor(Color.parseColor("#666666"))
        }
    }

    override fun getItemCount(): Int = listaProductos.size

    fun actualizarLista(nuevaLista: List<ListaCompra>) {
        listaProductos = nuevaLista
        notifyDataSetChanged()
    }

}