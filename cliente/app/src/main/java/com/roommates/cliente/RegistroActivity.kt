package com.roommates.cliente

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.roommates.cliente.model.RegistroRequest
import com.roommates.cliente.model.Usuario
import com.roommates.cliente.network.RetrofitCliente
import com.roommates.cliente.util.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        val sessionManager = SessionManager(this)
        val etUsuario = findViewById<EditText>(R.id.etUsuarioRegistro)
        val etPassword = findViewById<EditText>(R.id.etPasswordRegistro)
        val etConfirmar = findViewById<EditText>(R.id.etConfirmarPassword)
        val btnCrearCuenta = findViewById<Button>(R.id.btnCrearCuenta)

        btnCrearCuenta.setOnClickListener {
            val nombre = etUsuario.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmar = etConfirmar.text.toString()

            if (nombre.isEmpty() || password.isEmpty() || confirmar.isEmpty()) {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmar) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnCrearCuenta.isEnabled = false

            RetrofitCliente.api.registro(RegistroRequest(nombre, password))
                .enqueue(object : Callback<Usuario> {
                    override fun onResponse(call: Call<Usuario>, response: Response<Usuario>) {
                        btnCrearCuenta.isEnabled = true
                        val usuarioCreado = response.body()

                        if (response.isSuccessful && usuarioCreado != null) {
                            sessionManager.guardarUsuario(usuarioCreado)
                            val intent = Intent(this@RegistroActivity, HogarActivity::class.java)
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(intent)
                        }
                        else {
                            val errorMsg =
                                response.errorBody()?.string() ?: "Error ${response.code()}"
                            Toast.makeText(
                                this@RegistroActivity, "Servidor rechaza: $errorMsg",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<Usuario>, t: Throwable) {
                        btnCrearCuenta.isEnabled = true
                        Toast.makeText(
                            this@RegistroActivity,
                            "Fallo de red: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()

                    }

                })

        }
    }
}