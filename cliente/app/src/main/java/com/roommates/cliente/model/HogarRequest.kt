package com.roommates.cliente.model

data class HogarRequest(
    val nombreHogar: String,
    val password: String,
    val idUsuario: Long
)