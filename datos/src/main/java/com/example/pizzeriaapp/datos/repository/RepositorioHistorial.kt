package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.RegistroActividad

// Historial de actividades: cada accion sobre un pedido deja una linea.
interface RepositorioHistorial {
    // Agrega un registro al historial con el usuario que hizo la accion.
    suspend fun anotar(pedidoId: String, cliente: String, usuario: String, texto: String)

    // En orden de llegada (lo mas antiguo primero).
    suspend fun obtenerActuales(): List<RegistroActividad>

    // Reemplaza todo el historial por la lista indicada (al cargar los datos guardados).
    suspend fun restaurar(lista: List<RegistroActividad>)
}
