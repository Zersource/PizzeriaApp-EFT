package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.Pedido
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.datos.model.TamanoPizza
import com.example.pizzeriaapp.utilidades.Fecha
import kotlinx.coroutines.flow.StateFlow

// Contrato de acceso a los pedidos.
interface RepositorioPedidos {
    // Sube en uno con cada cambio, para que las pantallas abiertas se actualicen.
    val cambios: StateFlow<Int>

    // Lanza IllegalArgumentException si el cliente no esta registrado o el pedido no tiene productos.
    suspend fun registrar(
        cliente: Cliente,
        productos: List<Producto>,
        fecha: Fecha,
        direccion: String = "",
        tamano: TamanoPizza = TamanoPizza.MEDIANA,
        extras: List<String> = emptyList(),
        preferencias: String = ""
    ): Pedido

    suspend fun obtenerTodos(): List<Pedido>

    // Lectura inmediata, sin la carga simulada.
    suspend fun obtenerActuales(): List<Pedido>

    suspend fun buscar(id: String): Pedido?

    // Lanzan IllegalArgumentException si el pedido no existe o su estado no lo permite.
    suspend fun avanzar(id: String): Pedido

    suspend fun cancelar(id: String): Pedido

    suspend fun actualizar(
        id: String, direccion: String, preferencias: String, tamano: TamanoPizza, extras: List<String>
    ): Pedido

    // No se puede eliminar un pedido que va en camino.
    suspend fun eliminar(id: String): Pedido

    // Cuando se edita un cliente, sus pedidos pasan a mostrar los datos nuevos.
    suspend fun reemplazarCliente(anterior: Cliente, nuevo: Cliente)

    suspend fun restaurar(lista: List<Pedido>)
}
