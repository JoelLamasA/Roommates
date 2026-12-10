package com.roommates.cliente.model

data class Usuario(

    val id: Long,
    val nombreUsuario: String,
    val activo: Boolean,
    val rol: String,
    val idHogar: Long?,
    val nombreHogar: String?
)