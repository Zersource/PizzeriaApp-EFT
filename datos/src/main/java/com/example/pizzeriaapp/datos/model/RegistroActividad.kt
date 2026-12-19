package com.example.pizzeriaapp.datos.model

// Una linea del historial: que paso, con que pedido, quien lo hizo y cuando (milisegundos).
data class RegistroActividad(
    val marca: Long,
    val pedidoId: String,
    val cliente: String,
    val usuario: String,
    val texto: String
)
