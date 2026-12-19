package com.example.pizzeriaapp.datos.model

// Repartidor de la pizzeria: un Usuario (semana 2) que lleva los pedidos en camino.
class Repartidor(
    nombre: String,
    correo: String,
    telefono: String
) : Usuario(nombre, correo, telefono)
