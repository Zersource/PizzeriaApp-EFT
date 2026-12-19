package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cuenta
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Cuentas de usuario guardadas en memoria; avisa cada vez que cambian para persistirlas.
class CuentasEnMemoria(private val alCambiar: suspend () -> Unit = {}) : RepositorioCuentas {
    private val mutex = Mutex()
    private val cuentas = mutableMapOf<String, Cuenta>()

    override suspend fun buscar(usuario: String): Cuenta? =
        mutex.withLock { cuentas[usuario.trim().lowercase()] }

    override suspend fun guardar(cuenta: Cuenta) {
        mutex.withLock { cuentas[cuenta.usuario] = cuenta }
        alCambiar()
    }

    override suspend fun obtenerActuales(): List<Cuenta> = mutex.withLock { cuentas.values.toList() }

    override suspend fun restaurar(lista: List<Cuenta>) = mutex.withLock {
        cuentas.clear()
        lista.forEach { cuentas[it.usuario] = it }
    }
}
