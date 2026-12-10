package com.roommates.cliente.network

import com.roommates.cliente.model.ActualizarEstadoCompraRequest
import com.roommates.cliente.model.ActualizarEstadoTareaRequest
import com.roommates.cliente.model.CrearListaCompraRequest
import com.roommates.cliente.model.CrearTareaRequest
import com.roommates.cliente.model.HogarRequest
import com.roommates.cliente.model.ListaCompra
import com.roommates.cliente.model.LoginRequest
import com.roommates.cliente.model.RegistroRequest
import com.roommates.cliente.model.Tarea
import com.roommates.cliente.model.Usuario
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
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

    @GET("tareas/hogar/{idHogar}")
    fun obtenerTareasHogar(@Path("idHogar") idHogar: Long): Call<List<Tarea>>

    @POST("tareas/crear")
    fun crearTarea(@Body request: CrearTareaRequest): Call<Tarea>

    @PUT("tareas/{id}")
    fun actualizarEstadoTarea(
        @Path("id") id: Long,
        @Body request: ActualizarEstadoTareaRequest
    ): Call<Tarea>

    @DELETE("tareas/{id}")
    fun eliminarTarea(@Path("id") id: Long): Call<ResponseBody>

    @GET("lista_compra/hogar/{idHogar}")
    fun obtenerListaCompraHogar(@Path("idHogar") idHogar: Long): Call<List<ListaCompra>>

    @POST("lista_compra/crear")
    fun crearProducto(@Body request: CrearListaCompraRequest): Call<ListaCompra>

    @PUT("lista_compra/{id}")
    fun actualizarEstadoProducto(
        @Path("id") id: Long,
        @Body request: ActualizarEstadoCompraRequest
    ): Call<ListaCompra>

    @DELETE("lista_compra/{id}")
    fun eliminarProducto(@Path("id") id: Long): Call<ResponseBody>


}