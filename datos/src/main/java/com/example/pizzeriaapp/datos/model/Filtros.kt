package com.example.pizzeriaapp.datos.model

// Filtrado y ordenamiento de las listas (funciones puras: se prueban sin Android).

// Criterios de orden de la lista de pedidos.
enum class OrdenPedidos(val etiqueta: String) {
    RECIENTES("M\u00E1s recientes"),
    ANTIGUOS("M\u00E1s antiguos"),
    MAYOR_TOTAL("Mayor total"),
    CLIENTE("Cliente A-Z")
}

// Filtro de pedidos: estado (categoria), texto de busqueda y orden.
data class FiltroPedidos(
    val estado: EstadoPedido? = null,
    val texto: String = "",
    val orden: OrdenPedidos = OrdenPedidos.RECIENTES
)

// El texto busca en cliente, numero de pedido y nombre de productos.
fun List<Pedido>.filtrar(filtro: FiltroPedidos): List<Pedido> {
    val buscado = filtro.texto.trim()
    val coinciden = filter { pedido ->
        (filtro.estado == null || pedido.estado == filtro.estado) &&
            (buscado.isEmpty() ||
                pedido.cliente.nombre.contains(buscado, ignoreCase = true) ||
                pedido.id.contains(buscado, ignoreCase = true) ||
                pedido.productos.any { it.nombre.contains(buscado, ignoreCase = true) })
    }
    return when (filtro.orden) {
        OrdenPedidos.RECIENTES -> coinciden.sortedWith(compareByDescending<Pedido> { it.fecha }.thenByDescending { it.id })
        OrdenPedidos.ANTIGUOS -> coinciden.sortedWith(compareBy<Pedido> { it.fecha }.thenBy { it.id })
        OrdenPedidos.MAYOR_TOTAL -> coinciden.sortedByDescending { it.total }
        OrdenPedidos.CLIENTE -> coinciden.sortedBy { it.cliente.nombre.lowercase() }
    }
}

// Criterios de orden de la lista de clientes.
enum class OrdenClientes(val etiqueta: String) {
    NOMBRE_AZ("Nombre A-Z"),
    NOMBRE_ZA("Nombre Z-A")
}

// Filtra clientes por nombre, correo o telefono y los ordena segun el criterio.
fun List<Cliente>.filtrarClientes(texto: String, orden: OrdenClientes): List<Cliente> {
    val buscado = texto.trim()
    val coinciden = filter {
        buscado.isEmpty() || it.nombre.contains(buscado, ignoreCase = true) ||
            it.correo.contains(buscado, ignoreCase = true) || it.telefono.contains(buscado)
    }
    return if (orden == OrdenClientes.NOMBRE_AZ) coinciden.sortedBy { it.nombre.lowercase() }
    else coinciden.sortedByDescending { it.nombre.lowercase() }
}

// Historial: lo mas nuevo primero; el texto busca en pedido, cliente, usuario y descripcion.
fun List<RegistroActividad>.filtrarHistorial(texto: String): List<RegistroActividad> {
    val buscado = texto.trim()
    return filter {
        buscado.isEmpty() || it.pedidoId.contains(buscado, ignoreCase = true) ||
            it.cliente.contains(buscado, ignoreCase = true) || it.usuario.contains(buscado, ignoreCase = true) ||
            it.texto.contains(buscado, ignoreCase = true)
    }.reversed()
}
