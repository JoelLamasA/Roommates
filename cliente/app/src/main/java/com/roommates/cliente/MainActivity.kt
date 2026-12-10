package com.roommates.cliente

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.roommates.cliente.model.LoginRequest
import com.roommates.cliente.model.Usuario
import com.roommates.cliente.network.RetrofitCliente
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.content.Intent
import com.roommates.cliente.util.SessionManager

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        if (sessionManager.sesionActiva()) {
            irSiguientePantalla(sessionManager.obtenerIdHogar())
            return
        }
        setContentView(R.layout.activity_main)

        val etUsuario = findViewById<EditText>(R.id.etUsuarioLogin)
        val etPassword = findViewById<EditText>(R.id.etPasswordLogin)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)

        btnEntrar.setOnClickListener {
            val nombre = etUsuario.text.toString().trim()
            val password = etPassword.text.toString()

            if (nombre.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Rellena el usuario y la contraseña", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            btnEntrar.isEnabled = false

            RetrofitCliente.api.login(LoginRequest(nombre, password))
                .enqueue(object : Callback<Usuario?> {
                    override fun onResponse(call: Call<Usuario?>, response: Response<Usuario?>) {

                        btnEntrar.isEnabled = true
                        val usuarioLogeado = response.body()

                        if (response.isSuccessful && usuarioLogeado != null) {
                            sessionManager.guardarUsuario(usuarioLogeado)
                            irSiguientePantalla(usuarioLogeado.idHogar)
                        } else {
                            val errorMsg =
                                response.errorBody()?.string() ?: "Error ${response.code()}"
                            Toast.makeText(
                                this@MainActivity,
                                "Servidor rechaza: $errorMsg",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<Usuario?>, t: Throwable) {
                        btnEntrar.isEnabled = true
                        Toast.makeText(
                            this@MainActivity,
                            "Fallo de red: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })

        }

        val btnIrRegistro = findViewById<Button>(R.id.btnIrRegistro)
        btnIrRegistro.setOnClickListener {
            etUsuario.text.clear()
            etPassword.text.clear()
            startActivity(Intent(this, RegistroActivity::class.java))

        }
    }

    private fun irSiguientePantalla(idHogar: Long?) {
        val destino = if (idHogar == null) HogarActivity::class.java else HomeActivity::class.java
        val intent = Intent(this, destino)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}