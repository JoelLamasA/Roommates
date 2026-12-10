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
import com.roommates.cliente.model.ActualizarEstadoTareaRequest
import com.roommates.cliente.model.CrearTareaRequest
import com.roommates.cliente.model.Tarea
import com.roommates.cliente.network.RetrofitCliente
import com.roommates.cliente.util.SessionManager
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TareaActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var rvTareas: RecyclerView
    private lateinit var tvSinTareas: TextView
    private lateinit var adapter: TareaAdapter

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
        setContentView(R.layout.activity_tarea)

        rvTareas = findViewById(R.id.rvTareas)
        tvSinTareas = findViewById(R.id.tvSinTareas)
        rvTareas.layoutManager = LinearLayoutManager(this)

        adapter = TareaAdapter(
            listaTareas = emptyList(),
            alCambiarEstado = { tarea, marcado -> cambiarEstadoTarea(tarea, marcado) },
            alEliminar = { tarea -> confirmarEliminacion(tarea) }
        )
        rvTareas.adapter = adapter

        val btnNuevaTarea = findViewById<Button>(R.id.btnNuevaTarea)
        val btnVolverHome = findViewById<Button>(R.id.btnVolverHome)
        btnRecargar = findViewById(R.id.btnRecargarTareas)

        btnNuevaTarea.setOnClickListener {
            mostrarDialogoNuevaTarea()
        }

        btnRecargar.setOnClickListener {
            cargarTareas()
        }

        btnVolverHome.setOnClickListener {
            finish()
        }

        cargarTareas()
    }

    private fun cargarTareas() {
        btnRecargar.isEnabled = false
        RetrofitCliente.api.obtenerTareasHogar(idHogar).enqueue(object : Callback<List<Tarea>> {
            override fun onResponse(call: Call<List<Tarea>>, response: Response<List<Tarea>>) {
                btnRecargar.isEnabled = true

                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()
                    adapter.actualizarLista(lista)

                    if (lista.isEmpty()) {
                        tvSinTareas.visibility = View.VISIBLE
                        rvTareas.visibility = View.GONE
                    } else {
                        tvSinTareas.visibility = View.GONE
                        rvTareas.visibility = View.VISIBLE
                    }
                } else {
                    mostrarErrorServidor(response)
                }
            }

            override fun onFailure(call: Call<List<Tarea>>, t: Throwable) {
                btnRecargar.isEnabled = true
                Toast.makeText(this@TareaActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG)
                    .show()
            }
        })
    }

    private fun mostrarDialogoNuevaTarea() {
        val vistaDialogo = LayoutInflater.from(this).inflate(R.layout.dialog_crear_tarea, null)
        val etTitulo = vistaDialogo.findViewById<EditText>(R.id.etTituloTarea)
        val etDescripcion = vistaDialogo.findViewById<EditText>(R.id.etDescripcionTarea)

        AlertDialog.Builder(this)
            .setTitle("Nueva Tarea")
            .setView(vistaDialogo)
            .setPositiveButton("Guardar") { _, _ ->
                val titulo = etTitulo.text.toString().trim()
                val descripcion = etDescripcion.text.toString().trim()

                if (titulo.isEmpty()) {
                    Toast.makeText(this, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                } else {
                    crearTarea(titulo, descripcion.ifEmpty { null })
                }

            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun crearTarea(titulo: String, descripcion: String?) {
        val request = CrearTareaRequest(titulo, descripcion, idHogar)

        RetrofitCliente.api.crearTarea(request).enqueue(object : Callback<Tarea> {
            override fun onResponse(call: Call<Tarea>, response: Response<Tarea>) {

                if (response.isSuccessful) {
                    Toast.makeText(this@TareaActivity, "Tarea añadida", Toast.LENGTH_SHORT).show()
                    cargarTareas()
                } else {
                    mostrarErrorServidor(response)
                }
            }

            override fun onFailure(call: Call<Tarea>, t: Throwable) {
                Toast.makeText(this@TareaActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG)
                    .show()
            }
        })

    }

    private fun cambiarEstadoTarea(tarea: Tarea, marcada: Boolean) {
        val nuevoEstado = if (marcada) "COMPLETADA" else "PENDIENTE"
        val request = ActualizarEstadoTareaRequest(nuevoEstado)

        RetrofitCliente.api.actualizarEstadoTarea(tarea.id, request).enqueue(object : Callback<Tarea> {
            override fun onResponse(call: Call<Tarea>, response: Response<Tarea>) {

                if (response.isSuccessful) {
                    cargarTareas()
                } else {
                    mostrarErrorServidor(response)
                    cargarTareas()
                }
            }

            override fun onFailure(call: Call<Tarea>, t: Throwable) {
                Toast.makeText(this@TareaActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG).show()
                cargarTareas()
            }
        })
    }

    private fun confirmarEliminacion(tarea: Tarea) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar tarea")
            .setMessage("¿Seguro que quieres eliminar \"${tarea.titulo}\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarTarea(tarea.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarTarea(idTarea: Long) {
        RetrofitCliente.api.eliminarTarea(idTarea).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@TareaActivity, "Tarea eliminada", Toast.LENGTH_SHORT).show()
                    cargarTareas()
                }
                else {
                    mostrarErrorServidor(response)
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Toast.makeText(this@TareaActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun <T> mostrarErrorServidor(response: Response<T>) {
        val cuerpoError = response.errorBody()?.string()
        val mensajeError = if (cuerpoError.isNullOrBlank() || cuerpoError.trimStart().startsWith("{")) {
            "Error del servidor (${response.code()})"
        }
        else {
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