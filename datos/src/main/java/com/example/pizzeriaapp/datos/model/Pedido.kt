package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.Fecha

// Pedido: cliente, productos (un elemento por unidad), fecha, datos de entrega, tamano, ingredientes extra y estado.
// Es inmutable: cualquier cambio entrega una copia nueva.

// Pedido: cliente, productos, tamano, extras, direccion, preferencias, estado y repartidor. Es inmutable: cada cambio devuelve un pedido nuevo.
class Pedido(
    val id: String,
    val cliente: Cliente,
    val productos: List<Producto>,
    val fecha: Fecha,
    val direccion: String = "",
    val estado: EstadoPedido = EstadoPedido.EN_PREPARACION,
    val repartidor: Repartidor? = null,
    val tamano: TamanoPizza = TamanoPizza.MEDIANA,
    val extras: List<String> = emptyList(),
    val preferencias: String = ""
) {
    init {
        require(productos.isNotEmpty()) { "El pedido $id debe tener al menos un producto." }
    }

    val desglose: DesglosePedido = calcularDesglose(productos, fecha, tamano, extras.size)

    val total: Double
        get() = desglose.total

    // Combina dos pedidos del mismo cliente en uno solo y recalcula el total.
    operator fun plus(otro: Pedido): Pedido {
        require(cliente == otro.cliente) {
            "No se pueden combinar pedidos de clientes distintos (${cliente.nombre} y ${otro.cliente.nombre})."
        }
        val fechaCombinada = if (fecha > otro.fecha) fecha else otro.fecha
        return Pedido("$id+${otro.id}", cliente, productos + otro.productos, fechaCombinada, direccion)
    }

    // Pasa al estado siguiente. Al salir a reparto queda asignado el repartidor.
    fun avanzar(asignado: Repartidor? = repartidor): Pedido {
        val nuevo = requireNotNull(estado.siguiente) { "El pedido $id ya no puede avanzar (${estado.etiqueta})." }
        return copiar(estado = nuevo, repartidor = asignado)
    }

    // Pasa el pedido a cancelado; falla si ya fue entregado o cancelado (solo se cancela en preparacion o en camino).
    fun cancelar(): Pedido {
        require(estado.puedeCancelarse) { "El pedido $id ya no se puede cancelar (${estado.etiqueta})." }
        return copiar(estado = EstadoPedido.CANCELADO)
    }

    // Solo se puede editar mientras se prepara; despues el cliente ya espera algo distinto.
    fun editar(direccion: String, preferencias: String, tamano: TamanoPizza, extras: List<String>): Pedido {
        require(estado == EstadoPedido.EN_PREPARACION) {
            "El pedido $id ya no se puede editar (${estado.etiqueta})."
        }
        return copiar(direccion = direccion, preferencias = preferencias, tamano = tamano, extras = extras)
    }

    // Devuelve el pedido con los datos actualizados del cliente.
    fun conCliente(nuevo: Cliente): Pedido = copiar(cliente = nuevo)

    // Copia el pedido cambiando solo los campos indicados.
    private fun copiar(
        cliente: Cliente = this.cliente,
        direccion: String = this.direccion,
        estado: EstadoPedido = this.estado,
        repartidor: Repartidor? = this.repartidor,
        tamano: TamanoPizza = this.tamano,
        extras: List<String> = this.extras,
        preferencias: String = this.preferencias
    ) = Pedido(id, cliente, productos, fecha, direccion, estado, repartidor, tamano, extras, preferencias)

    // Permite  val (cliente, productos, total) = pedido
    operator fun component1(): Cliente = cliente
    operator fun component2(): List<Producto> = productos
    operator fun component3(): Double = total

    override fun toString(): String = "Pedido $id de ${cliente.nombre}"
}
