package com.example.pizzeriaapp.datos.model

// Foto de los clientes y pedidos en un momento dado.
data class EstadoPizzeria(
    val clientes: List<Cliente> = emptyList(),
    val pedidos: List<Pedido> = emptyList()
) {
    val totalClientes: Int get() = clientes.size
    val totalPedidos: Int get() = pedidos.size

    // Ultimo cliente que quedo registrado (los duplicados rechazados no cuentan).
    val ultimoCliente: Cliente? get() = clientes.lastOrNull()
}
