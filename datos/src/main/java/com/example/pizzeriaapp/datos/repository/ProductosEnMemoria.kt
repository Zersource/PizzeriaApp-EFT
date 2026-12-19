package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Producto
import kotlinx.coroutines.delay

// Catalogo de productos guardado en una lista local.
class ProductosEnMemoria(private val catalogo: List<Producto> = catalogoInicial) : RepositorioProductos {
    override suspend fun obtenerTodos(): List<Producto> {
        delay(TIEMPO_CARGA_MS)
        return catalogo
    }

    override suspend fun buscarPorNombres(nombres: Collection<String>): List<Producto> =
        catalogo.filter { it.nombre in nombres }
}
