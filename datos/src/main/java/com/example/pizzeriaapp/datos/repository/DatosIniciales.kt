package com.example.pizzeriaapp.datos.repository

import com.example.pizzeriaapp.datos.model.Bebida
import com.example.pizzeriaapp.datos.model.Cliente
import com.example.pizzeriaapp.datos.model.Combo
import com.example.pizzeriaapp.datos.model.Cuenta
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.Pizza
import com.example.pizzeriaapp.datos.model.Repartidor
import com.example.pizzeriaapp.datos.model.Producto
import com.example.pizzeriaapp.utilidades.Fecha
import com.example.pizzeriaapp.utilidades.formatearTelefono

// Productos de la carta. Los precios son de ejemplo: el caso no los entrega.
private val margarita = Pizza("Margarita", 8500.0)
private val pepperoni = Pizza("Pepperoni", 10500.0)
private val hawaiana = Pizza("Hawaiana", 10000.0)
private val cola = Bebida("Coca-Cola 500cc", 1800.0)
private val familiar = Combo("Familiar", 21000.0, listOf(pepperoni, margarita, cola))

val catalogoInicial: List<Producto> = listOf(margarita, pepperoni, hawaiana, cola, familiar)

// Datos de ejemplo (los mismos de las semanas anteriores): dos clientes, un duplicado rechazado y un pedido de cada cliente.
suspend fun cargarDatosIniciales(clientes: RepositorioClientes, pedidos: RepositorioPedidos) {
    val ana = Cliente("Ana Perez", "ana.perez@correo.cl", formatearTelefono("56 322 123 4567") ?: "sin telefono", "Av. Libertad 123", "Sin cebolla")
    val anaRepetida = Cliente("Ana Perez", "ana.perez@correo.cl", "+56 (322) 999-8888")
    val carlos = Cliente("Carlos Mora", "carlos.mora@correo.cl", "+56 (341) 555-0188", "Calle Valparaiso 456")

    // Si Ana ya estaba, los datos se cargaron antes y no se repiten los pedidos.
    if (!clientes.registrar(ana)) return
    clientes.registrar(carlos)
    clientes.registrar(anaRepetida) // rechazado: mismo nombre y correo que ana

    pedidos.registrar(ana, listOf(margarita, pepperoni, cola), Fecha(2026, 11, 14), "Av. Libertad 123")
    pedidos.registrar(carlos, listOf(hawaiana, hawaiana, familiar), Fecha(2026, 12, 5), "Calle Valparaiso 456")
}

// Repartidores de ejemplo: el caso no entrega nombres.
val repartidoresIniciales: List<Repartidor> = listOf(
    Repartidor("Pedro Rojas", "pedro.rojas@correo.cl", "+56 (322) 111-0001"),
    Repartidor("Camila Diaz", "camila.diaz@correo.cl", "+56 (322) 111-0002")
)

// Cuentas de ejemplo para entrar a la app (claves y respuestas de prueba, el caso no entrega usuarios).
suspend fun sembrarCuentas(cuentas: RepositorioCuentas) {
    cuentas.guardar(Cuenta.crear("admin", "Pizza2026", Rol.PERSONAL, "", "\u00BFCu\u00E1l es tu pizza favorita?", "margarita"))
    cuentas.guardar(Cuenta.crear("ana", "Ana2026", Rol.CLIENTE, "Ana Perez", "\u00BFCu\u00E1l es tu pizza favorita?", "hawaiana"))
}
