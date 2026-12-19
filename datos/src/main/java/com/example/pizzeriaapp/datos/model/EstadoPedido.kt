package com.example.pizzeriaapp.datos.model

// Ciclo de un pedido: en preparacion, en camino y entregado. Puede cancelarse antes de llegar.
enum class EstadoPedido(val etiqueta: String) {
    EN_PREPARACION("En preparaci\u00F3n"),
    EN_CAMINO("En camino"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    val siguiente: EstadoPedido?
        get() = when (this) {
            EN_PREPARACION -> EN_CAMINO
            EN_CAMINO -> ENTREGADO
            ENTREGADO, CANCELADO -> null
        }

    val puedeCancelarse: Boolean
        get() = siguiente != null
}
