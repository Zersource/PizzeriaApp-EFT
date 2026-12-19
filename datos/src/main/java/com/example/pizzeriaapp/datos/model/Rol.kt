package com.example.pizzeriaapp.datos.model

// Tipo de usuario del sistema: el personal gestiona todo; el cliente solo consulta lo suyo.
enum class Rol(val etiqueta: String) {
    PERSONAL("Personal"),
    CLIENTE("Cliente")
}
