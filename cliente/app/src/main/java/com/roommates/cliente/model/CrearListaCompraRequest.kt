package com.roommates.cliente.model

data class CrearListaCompraRequest (

    val nombre: String,
    val cantidad: String?,
    val idHogar: Long
)