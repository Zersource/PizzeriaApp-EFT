package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.Fecha

// Promociones de la pizzeria. Las fechas y los textos son de ejemplo: el caso no los entrega.
data class Promocion(val nombre: String, val desde: Fecha, val hasta: Fecha, val mensaje: String)

val PROMOCIONES: List<Promocion> = listOf(
    Promocion("Promo Noviembre", Fecha(2026, 11, 1), Fecha(2026, 11, 30), "15% de descuento en todos los pedidos de noviembre."),
    Promocion("Promo Navidad", Fecha(2026, 12, 15), Fecha(2026, 12, 31), "15% de descuento en todos tus pedidos hasta el 31 de diciembre.")
)

// Promociones cuyo periodo incluye la fecha indicada.
fun promocionesVigentes(hoy: Fecha): List<Promocion> = PROMOCIONES.filter { hoy in it.desde..it.hasta }
