package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.crearEnlacePedido
import com.example.pizzeriaapp.utilidades.formatoPesos

// Texto que se comparte con otra aplicacion (correo, mensaje de texto, etc.).
fun textoCompartir(pedido: Pedido): String =
    "Pedido ${pedido.id} de ${pedido.cliente.nombre}\n" +
        "Estado: ${pedido.estado.etiqueta}\n" +
        "Productos: ${pedido.productos.joinToString { it.nombre }}\n" +
        "Total: ${formatoPesos(pedido.total)}\n" +
        "Confirmaci\u00F3n: ${crearEnlacePedido(pedido.id)}"

// Aviso para el cliente. Solo hay aviso cuando el pedido va en camino o ya llego.
fun avisoParaCliente(pedido: Pedido): String? = when (pedido.estado) {
    EstadoPedido.EN_CAMINO ->
        "${pedido.cliente.nombre}, tu pedido ${pedido.id} va en camino con ${pedido.repartidor?.nombre ?: "nuestro repartidor"}."
    EstadoPedido.ENTREGADO -> "${pedido.cliente.nombre}, tu pedido ${pedido.id} ha llegado."
    EstadoPedido.EN_PREPARACION, EstadoPedido.CANCELADO -> null
}

// Avisos del seguimiento automatico (notificaciones con recordatorios y alertas).
fun avisoRecibido(pedido: Pedido): String =
    "${pedido.cliente.nombre}, recibimos tu pedido ${pedido.id}. Lo estamos preparando."

// Recordatorio: el pedido sigue en preparacion pasado un rato.
fun avisoDemora(pedido: Pedido): String =
    "Recordatorio: el pedido ${pedido.id} de ${pedido.cliente.nombre} sigue en preparaci\u00F3n. Revisa si ya puede salir a reparto."

// Alerta para el cliente: el repartidor esta por llegar.
fun avisoProximo(pedido: Pedido): String =
    "${pedido.cliente.nombre}, tu pedido ${pedido.id} est\u00E1 pr\u00F3ximo a ser entregado. Ten listo el pago."

// Promociones vigentes para el cliente.
fun avisoPromocion(promociones: List<Promocion>): String = promociones.joinToString("\n") { "${it.nombre}: ${it.mensaje}" }
