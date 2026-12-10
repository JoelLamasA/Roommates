package com.roommates.cliente.model

data class Tarea (

    val id: Long,
    val titulo: String,
    val descripcion: String?,
    val fechaCreacion: String?,
    val estado: String,
    val idHogar: Long
)


