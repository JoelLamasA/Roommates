package com.roommates.cliente.network

import com.roommates.cliente.model.LoginRequest
import com.roommates.cliente.model.RegistroRequest
import com.roommates.cliente.model.Usuario
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("usuarios/login")
    fun login(@Body request: LoginRequest): Call<Usuario>

    @POST("usuarios/registro")
    fun registro(@Body request: RegistroRequest): Call<Usuario>

}