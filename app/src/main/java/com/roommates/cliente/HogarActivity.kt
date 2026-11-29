package com.roommates.cliente

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.roommates.cliente.model.HogarRequest
import com.roommates.cliente.model.Usuario
import com.roommates.cliente.network.RetrofitCliente
import com.roommates.cliente.util.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HogarActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var etNombreHogar: EditText
    private lateinit var etPasswordHogar: EditText
    private lateinit var btnCrearHogar: Button
    private lateinit var btnUnirseHogar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        val idUsuario = sessionManager.obtenerIdUsuario()

        if (idUsuario == -1L) {
            navegar(MainActivity::class.java)
            return
        }

        if (sessionManager.obtenerIdHogar() != null){
            navegar(HomeActivity::class.java)
            return
        }

        setContentView(R.layout.activity_hogar)

        val tvSaludo = findViewById<TextView>(R.id.tvSaludoHogar)
        val nombreUsuario = sessionManager.obtenerNombreUsuario() ?: ""
        tvSaludo.text = "Hola, $nombreUsuario"

        etNombreHogar = findViewById(R.id.etNombreHogar)
        etPasswordHogar = findViewById(R.id.etPasswordHogar)
        btnCrearHogar = findViewById(R.id.btnCrearHogar)
        btnUnirseHogar = findViewById(R.id.btnUnirseHogar)
        val btnCerrarSesion = findViewById<Button>(R.id.btnCerrarSesionHogar)

        btnCrearHogar.setOnClickListener {
            enviarSolicitudHogar(crear = true, idUsuario = idUsuario)
        }

        btnUnirseHogar.setOnClickListener {
            enviarSolicitudHogar(crear = false, idUsuario = idUsuario)
        }

        btnCerrarSesion.setOnClickListener {
            sessionManager.cerrarSesion()
            navegar(MainActivity::class.java)
        }

    }

    private fun enviarSolicitudHogar(crear: Boolean, idUsuario: Long) {

        val nombreHogar = etNombreHogar.text.toString().trim()
        val password = etPasswordHogar.text.toString()

        if (nombreHogar.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Rellena el nombre y la contraseña del hogar", Toast.LENGTH_SHORT).show()
            return
        }
        btnCrearHogar.isEnabled = false
        btnUnirseHogar.isEnabled = false

        val request = HogarRequest(nombreHogar, password, idUsuario)
        val llamada = if (crear) {
            RetrofitCliente.api.crearHogar(request)
        }
        else {
            RetrofitCliente.api.unirseHogar(request)
        }
        llamada.enqueue(object : Callback<Usuario> {
            override fun onResponse(call: Call<Usuario>, response: Response<Usuario>) {
                btnCrearHogar.isEnabled = true
                btnUnirseHogar.isEnabled = true

                val usuarioActualizado = response.body()

                if (response.isSuccessful && usuarioActualizado != null) {
                    sessionManager.guardarUsuario(usuarioActualizado)
                    navegar(HomeActivity::class.java)
                }
                else {
                    val cuerpoError = response.errorBody()?.string()
                    val mensajeError = if (cuerpoError.isNullOrBlank() || cuerpoError.trimStart().startsWith("{")) {
                        "Error del servidor (${response.code()})"
                    }
                    else {
                        cuerpoError
                    }
                    Toast.makeText(this@HogarActivity, mensajeError, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<Usuario>, t: Throwable) {
                btnCrearHogar.isEnabled = true
                btnUnirseHogar.isEnabled = true
                Toast.makeText(this@HogarActivity, "Fallo de red: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun navegar(destino: Class<*>) {
        val intent = Intent(this, destino)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}