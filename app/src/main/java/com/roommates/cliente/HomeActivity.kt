package com.roommates.cliente

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.roommates.cliente.util.SessionManager
import com.roommates.cliente.model.Usuario
import com.roommates.cliente.network.RetrofitCliente
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var tvListaCompaneros: TextView
    private lateinit var btnRecargar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        val idUsuario = sessionManager.obtenerIdUsuario()
        val idHogar = sessionManager.obtenerIdHogar()

        if (idUsuario == -1L) {
            navegar(MainActivity::class.java)
            return
        }

        if (idHogar == null) {
            navegar(HogarActivity::class.java)
            return
        }

        setContentView(R.layout.activity_home)

        val tvInfoUsuario = findViewById<TextView>(R.id.tvInfoUsuario)
        tvListaCompaneros = findViewById(R.id.tvListaCompaneros)
        btnRecargar = findViewById(R.id.btnRecargarCompaneros)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesionHome)
        val btnIrTareas = findViewById<Button>(R.id.btnIrTareas)
        val btnIrListaCompra = findViewById<Button>(R.id.btnIrListaCompra)

        val nombre = sessionManager.obtenerNombreUsuario() ?: ""
        val rol = sessionManager.obtenerRol() ?: ""
        val nombreHogar = sessionManager.obtenerNombreHogar() ?: ""
        tvInfoUsuario.text = "Usuario: $nombre ($rol)\nHogar: $nombreHogar"

        btnIrTareas.setOnClickListener {
            startActivity(Intent(this, TareaActivity::class.java))
        }

        btnIrListaCompra.setOnClickListener {
            startActivity(Intent(this, ListaCompraActivity::class.java))
        }

        btnRecargar.setOnClickListener {
            cargarCompaneros(idHogar)
        }

        btnCerrarSesion.setOnClickListener {
            sessionManager.cerrarSesion()
            navegar(MainActivity::class.java)
        }

        cargarCompaneros(idHogar)

    }

    private fun cargarCompaneros(idHogar: Long) {
        btnRecargar.isEnabled = false
        tvListaCompaneros.text = "Cargando compañeros..."

        RetrofitCliente.api.obtenerCompaneros(idHogar)
            .enqueue(object : Callback<List<Usuario>> {
                override fun onResponse(
                    call: Call<List<Usuario>>,
                    response: Response<List<Usuario>>) {

                    btnRecargar.isEnabled = true
                    val lista = response.body()

                    if (response.isSuccessful && lista != null) {
                        tvListaCompaneros.text = if (lista.isEmpty()){
                            "No hay usuarios en este hogar"
                        }
                        else {
                            lista.joinToString("\n") {"• ${it.nombreUsuario} (${it.rol})"}
                        }

                    }
                    else {
                        val cuerpoError = response.errorBody()?.string()
                        val mensajeError = if (cuerpoError.isNullOrBlank() || cuerpoError.trim().startsWith("{")) {
                            "Error del servidor (${response.code()})"
                        }
                        else {
                            cuerpoError
                        }
                        tvListaCompaneros.text = "Error al cargar: $mensajeError"
                    }

                }

                override fun onFailure(call: Call<List<Usuario>>, t: Throwable) {
                    btnRecargar.isEnabled = true
                    tvListaCompaneros.text = "Fallo de red: ${t.message}"
                    Toast.makeText(this@HomeActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG).show()
                }
            })
    }

    private fun navegar(destino: Class<*>) {
        val intent = Intent(this, destino)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

}