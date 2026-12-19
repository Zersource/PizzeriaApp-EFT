package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.RegistroActividad

// Historial de actividades: cada accion sobre un pedido deja una linea.
interface RepositorioHistorial {
    suspend fun anotar(pedidoId: String, cliente: String, usuario: String, texto: String)

    // En orden de llegada (lo mas antiguo primero).
    suspend fun obtenerActuales(): List<RegistroActividad>

    suspend fun restaurar(lista: List<RegistroActividad>)
}
