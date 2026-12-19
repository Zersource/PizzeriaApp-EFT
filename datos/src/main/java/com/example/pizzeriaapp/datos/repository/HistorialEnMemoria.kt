package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.RegistroActividad
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Historial de actividad guardado en memoria; cada registro nuevo se persiste.
class HistorialEnMemoria(
    private val reloj: () -> Long = { System.currentTimeMillis() },
    private val alCambiar: suspend () -> Unit = {}
) : RepositorioHistorial {
    private val mutex = Mutex()
    private val registros = mutableListOf<RegistroActividad>()

    override suspend fun anotar(pedidoId: String, cliente: String, usuario: String, texto: String) {
        mutex.withLock { registros.add(RegistroActividad(reloj(), pedidoId, cliente, usuario, texto)) }
        alCambiar()
    }

    override suspend fun obtenerActuales(): List<RegistroActividad> = mutex.withLock { registros.toList() }

    override suspend fun restaurar(lista: List<RegistroActividad>) = mutex.withLock {
        registros.clear()
        registros.addAll(lista)
        Unit
    }
}
