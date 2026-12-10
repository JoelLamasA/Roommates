package com.roommates.cliente.model

data class ListaCompra (

    val id: Long,
    val nombre: String,
    val cantidad: String?,
    val comprado: Boolean,
    val idHogar: Long

)
