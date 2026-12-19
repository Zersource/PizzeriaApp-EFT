package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Guarda los clientes en una lista local. El Mutex evita que dos corrutinas se pisen.
// alCambiar avisa que hubo un cambio, para que el contenedor lo guarde en disco.
class ClientesEnMemoria(private val alCambiar: suspend () -> Unit = {}) : RepositorioClientes {
    private val mutex = Mutex()
    private val clientes = mutableListOf<Cliente>()

    override suspend fun registrar(cliente: Cliente): Boolean {
        val agregado = mutex.withLock { if (clientes.contains(cliente)) false else clientes.add(cliente) }
        if (agregado) alCambiar()
        return agregado
    }

    override suspend fun actualizar(original: Cliente, nuevo: Cliente): Boolean {
        val cambiado = mutex.withLock {
            val posicion = clientes.indexOf(original)
            when {
                posicion < 0 -> false
                nuevo != original && clientes.contains(nuevo) -> false
                else -> { clientes[posicion] = nuevo; true }
            }
        }
        if (cambiado) alCambiar()
        return cambiado
    }

    override suspend fun eliminar(cliente: Cliente): Boolean {
        val quitado = mutex.withLock { clientes.remove(cliente) }
        if (quitado) alCambiar()
        return quitado
    }

    override suspend fun estaRegistrado(cliente: Cliente): Boolean = mutex.withLock {
        clientes.contains(cliente)
    }

    override suspend fun obtenerTodos(): List<Cliente> {
        delay(TIEMPO_CARGA_MS)
        return obtenerActuales()
    }

    override suspend fun obtenerActuales(): List<Cliente> = mutex.withLock { clientes.toList() }

    override suspend fun restaurar(lista: List<Cliente>) = mutex.withLock {
        clientes.clear()
        clientes.addAll(lista)
        Unit
    }
}
