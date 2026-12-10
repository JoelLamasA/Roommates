package com.roommates.cliente

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.roommates.cliente.model.ActualizarEstadoCompraRequest
import com.roommates.cliente.model.CrearListaCompraRequest
import com.roommates.cliente.model.ListaCompra
import com.roommates.cliente.network.RetrofitCliente
import com.roommates.cliente.util.SessionManager
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ListaCompraActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var rvListaCompra: RecyclerView
    private lateinit var tvSinProductos: TextView
    private lateinit var adapter: ListaCompraAdapter
    private lateinit var btnRecargar: Button
    private var idHogar: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        val idUsuario = sessionManager.obtenerIdUsuario()
        val hogarGuardado = sessionManager.obtenerIdHogar()

        if (idUsuario == -1L) {
            navegar(MainActivity::class.java)
            return
        }
        if (hogarGuardado == null) {
            navegar(HogarActivity::class.java)
            return
        }

        idHogar = hogarGuardado
        setContentView(R.layout.activity_lista_compra)

        rvListaCompra = findViewById(R.id.rvListaCompra)
        tvSinProductos = findViewById(R.id.tvSinProductos)
        rvListaCompra.layoutManager = LinearLayoutManager(this)

        adapter = ListaCompraAdapter(
            listaProductos = emptyList(),
            alCambiarEstado = { producto, marcado -> cambiarEstadoProducto(producto, marcado) },
            alEliminar = { producto -> confirmarEliminacion(producto) }
        )
        rvListaCompra.adapter = adapter

        val btnNuevoProducto = findViewById<Button>(R.id.btnNuevoProducto)
        val btnVolverHome = findViewById<Button>(R.id.btnVolverHome)
        btnRecargar = findViewById(R.id.btnRecargarProductos)
        btnRecargar.setOnClickListener {
            cargarProductos()
        }

        btnNuevoProducto.setOnClickListener {
            mostrarDialogoNuevoProducto()
        }

        btnVolverHome.setOnClickListener {
            finish()
        }

        cargarProductos()
    }

    private fun cargarProductos() {
        btnRecargar.isEnabled = false

        RetrofitCliente.api.obtenerListaCompraHogar(idHogar).enqueue(object : Callback<List<ListaCompra>> {
            override fun onResponse(call: Call<List<ListaCompra>>, response: Response<List<ListaCompra>>) {
                btnRecargar.isEnabled = true

                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()
                    adapter.actualizarLista(lista)

                    if (lista.isEmpty()) {
                        tvSinProductos.visibility = View.VISIBLE
                        rvListaCompra.visibility = View.GONE
                    } else {
                        tvSinProductos.visibility = View.GONE
                        rvListaCompra.visibility = View.VISIBLE
                    }
                } else {
                    mostrarErrorServidor(response)
                }
            }

            override fun onFailure(call: Call<List<ListaCompra>>, t: Throwable) {
                btnRecargar.isEnabled = true
                Toast.makeText(this@ListaCompraActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG)
                    .show()
            }
        })
    }

    private fun mostrarDialogoNuevoProducto() {

        val vistaDialogo = LayoutInflater.from(this).inflate(R.layout.dialog_crear_producto, null)
        val etNombre = vistaDialogo.findViewById<EditText>(R.id.etNombreProducto)
        val etCantidad = vistaDialogo.findViewById<EditText>(R.id.etCantidadProducto)

        AlertDialog.Builder(this)
            .setTitle("Nuevo Producto")
            .setView(vistaDialogo)
            .setPositiveButton("Añadir") { _, _ ->
                val nombre = etNombre.text.toString().trim()
                val cantidad = etCantidad.text.toString().trim()

                if (nombre.isEmpty()) {
                    Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show()
                } else {
                    crearProducto(nombre, cantidad.ifEmpty { null })
                }

            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun crearProducto(nombre: String, cantidad: String?) {
        val request = CrearListaCompraRequest(nombre, cantidad, idHogar)

        RetrofitCliente.api.crearProducto(request).enqueue(object : Callback<ListaCompra> {
            override fun onResponse(call: Call<ListaCompra>, response: Response<ListaCompra>) {

                if (response.isSuccessful) {
                    Toast.makeText(this@ListaCompraActivity, "Producto añadido", Toast.LENGTH_SHORT).show()
                    cargarProductos()
                } else {
                    mostrarErrorServidor(response)
                }
            }

            override fun onFailure(call: Call<ListaCompra>, t: Throwable) {
                Toast.makeText(this@ListaCompraActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG)
                    .show()
            }
        })

    }

    private fun cambiarEstadoProducto(producto: ListaCompra, marcado: Boolean) {

        val request = ActualizarEstadoCompraRequest(marcado)

        RetrofitCliente.api.actualizarEstadoProducto(producto.id, request)
            .enqueue(object : Callback<ListaCompra> {
                override fun onResponse(call: Call<ListaCompra>, response: Response<ListaCompra>) {

                    if (response.isSuccessful) {
                        cargarProductos()
                    } else {
                        mostrarErrorServidor(response)
                        cargarProductos()
                    }
                }

                override fun onFailure(call: Call<ListaCompra>, t: Throwable) {
                    Toast.makeText(
                        this@ListaCompraActivity,
                        "Fallo de red: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    cargarProductos()
                }
            })
    }

    private fun confirmarEliminacion(producto: ListaCompra) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Seguro que quieres eliminar \"${producto.nombre}\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarProducto(producto.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarProducto(idProducto: Long) {
        RetrofitCliente.api.eliminarProducto(idProducto).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@ListaCompraActivity, "Producto eliminado", Toast.LENGTH_SHORT).show()
                    cargarProductos()
                } else {
                    mostrarErrorServidor(response)
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Toast.makeText(this@ListaCompraActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG)
                    .show()
            }
        })
    }

    private fun <T> mostrarErrorServidor(response: Response<T>) {
        val cuerpoError = response.errorBody()?.string()
        val mensajeError =
            if (cuerpoError.isNullOrBlank() || cuerpoError.trimStart().startsWith("{")) {
                "Error del servidor (${response.code()})"
            } else {
                cuerpoError
            }
        Toast.makeText(this, mensajeError, Toast.LENGTH_LONG).show()
    }

    private fun navegar(destino: Class<*>) {
        val intent = Intent(this, destino)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}