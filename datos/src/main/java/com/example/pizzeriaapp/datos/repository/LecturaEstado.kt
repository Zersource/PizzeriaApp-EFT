package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.EstadoPizzeria
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

// Lee clientes y pedidos al mismo tiempo, para esperar una sola carga.
suspend fun leerEstado(clientes: RepositorioClientes, pedidos: RepositorioPedidos): EstadoPizzeria =
    coroutineScope {
        val listaClientes = async { clientes.obtenerTodos() }
        val listaPedidos = async { pedidos.obtenerTodos() }
        EstadoPizzeria(listaClientes.await(), listaPedidos.await())
    }
