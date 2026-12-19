package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente

// Contrato de acceso a los clientes. Los ViewModel dependen de esta interfaz, no de la implementacion.
interface RepositorioClientes {
    // true si se registro; false si ya existia un cliente igual (mismo nombre y correo).
    suspend fun registrar(cliente: Cliente): Boolean

    // Reemplaza los datos de un cliente. false si no existe o si el nuevo nombre y correo ya son de otro cliente.
    suspend fun actualizar(original: Cliente, nuevo: Cliente): Boolean

    // false si el cliente no existe.
    suspend fun eliminar(cliente: Cliente): Boolean

    // Indica si ya existe un cliente igual (mismo nombre y correo).
    suspend fun estaRegistrado(cliente: Cliente): Boolean

    // Devuelve todos los clientes.
    suspend fun obtenerTodos(): List<Cliente>

    // Lectura inmediata, sin la carga simulada (Content Provider y refrescos).
    suspend fun obtenerActuales(): List<Cliente>

    // Carga la lista guardada al abrir la app (no se vuelve a guardar).
    suspend fun restaurar(lista: List<Cliente>)
}
