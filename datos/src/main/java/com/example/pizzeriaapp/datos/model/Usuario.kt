package com.example.pizzeriaapp.datos.model

// Usuario base de la pizzeria (semana 2). Cliente lo extiende (semana 3).
open class Usuario(
    val nombre: String,
    val correo: String,
    val telefono: String
) {
    init {
        require(nombre.isNotBlank()) { "El nombre del usuario no puede estar vacio." }
    }

    override fun toString(): String = "Usuario $nombre <$correo>"
}
