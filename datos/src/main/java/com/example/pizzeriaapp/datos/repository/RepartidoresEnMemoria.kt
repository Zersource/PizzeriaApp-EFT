package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Repartidor

// Repartidores guardados en memoria (lista fija de ejemplo).
class RepartidoresEnMemoria(private val lista: List<Repartidor> = repartidoresIniciales) : RepositorioRepartidores {
    override suspend fun obtenerTodos(): List<Repartidor> = lista
}
