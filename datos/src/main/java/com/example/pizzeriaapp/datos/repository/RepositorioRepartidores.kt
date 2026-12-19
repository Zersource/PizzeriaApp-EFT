package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Repartidor

// Contrato de consulta de los repartidores.
interface RepositorioRepartidores {
    // Devuelve todos los repartidores.
    suspend fun obtenerTodos(): List<Repartidor>
}
