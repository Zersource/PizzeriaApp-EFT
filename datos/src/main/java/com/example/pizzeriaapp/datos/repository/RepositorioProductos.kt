package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Producto

// Contrato de consulta del catalogo de productos.
interface RepositorioProductos {
    suspend fun obtenerTodos(): List<Producto>

    // Productos del catalogo cuyos nombres estan en la seleccion.
    suspend fun buscarPorNombres(nombres: Collection<String>): List<Producto>
}
