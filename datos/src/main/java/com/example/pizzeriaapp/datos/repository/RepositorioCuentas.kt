package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cuenta

interface RepositorioCuentas {
    suspend fun buscar(usuario: String): Cuenta?

    // Crea la cuenta o reemplaza la que tenga el mismo usuario.
    suspend fun guardar(cuenta: Cuenta)

    suspend fun obtenerActuales(): List<Cuenta>

    suspend fun restaurar(lista: List<Cuenta>)
}
