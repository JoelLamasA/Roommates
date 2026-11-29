package com.roommates.cliente.network

import com.roommates.cliente.model.HogarRequest
import com.roommates.cliente.model.LoginRequest
import com.roommates.cliente.model.RegistroRequest
import com.roommates.cliente.model.Usuario
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("usuarios/login")
    fun login(@Body request: LoginRequest): Call<Usuario>

    @POST("usuarios/registro")
    fun registro(@Body request: RegistroRequest): Call<Usuario>

    @POST("hogares/crear")
    fun crearHogar(@Body request: HogarRequest): Call<Usuario>

    @POST("hogares/unirse")
    fun unirseHogar(@Body request: HogarRequest): Call<Usuario>

    @GET("usuarios/hogar/{idHogar}")
    fun obtenerCompaneros(@Path("idHogar") idHogar: Long): Call<List<Usuario>>

}