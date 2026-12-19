package com.example.pizzeriaapp.utilidades

// Enlace externo de confirmacion de pedido: pizzeria://pedido/P-001
private val REGEX_ENLACE = Regex("^pizzeria://pedido/(P-\\d{3,})$")

// Arma el enlace profundo que abre un pedido.
fun crearEnlacePedido(id: String): String = "pizzeria://pedido/$id"

// Devuelve el numero de pedido del enlace, o null si el enlace no es valido.
fun pedidoDesdeEnlace(enlace: String?): String? =
    enlace?.let { REGEX_ENLACE.matchEntire(it)?.groupValues?.get(1) }
