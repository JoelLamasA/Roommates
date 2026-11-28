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

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
                            Toast.makeText(
                                this@MainActivity,
                                "Login OK -> ID: ${usuarioLogeado.id}",
                                Toast.LENGTH_LONG
                            ).show()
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
}