package com.example.pizzeriaapp.ui.viewmodel

import com.example.pizzeriaapp.datos.model.EstadoPizzeria

// Mensaje de resumen de la pantalla inicial: total de clientes, total de pedidos y ultimo cliente.
fun mensajeResumen(estado: EstadoPizzeria): String {
    val ultimo = estado.ultimoCliente?.nombre ?: "ninguno"
    return "Total de clientes registrados: ${estado.totalClientes}\n" +
        "Total de pedidos realizados: ${estado.totalPedidos}\n" +
        "\u00DAltimo cliente registrado: $ultimo"
}
