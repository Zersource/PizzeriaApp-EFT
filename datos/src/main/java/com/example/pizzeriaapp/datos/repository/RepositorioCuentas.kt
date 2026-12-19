package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cuenta

// Acceso a las cuentas de usuario.
interface RepositorioCuentas {
    // Busca una cuenta por su usuario; null si no existe.
    suspend fun buscar(usuario: String): Cuenta?

    // Crea la cuenta o reemplaza la que tenga el mismo usuario.
    suspend fun guardar(cuenta: Cuenta)

    // Devuelve las cuentas actuales, para guardarlas.
    suspend fun obtenerActuales(): List<Cuenta>

    // Reemplaza todas las cuentas por la lista indicada (al cargar los datos guardados).
    suspend fun restaurar(lista: List<Cuenta>)
}
