package com.example.pizzeriaapp.datos.model

import com.example.pizzeriaapp.utilidades.Fecha

// Calculo del total con descuentos e impuestos (logica de la semana 3).
// Los valores de descuento, IVA y fechas son de ejemplo: el caso no los entrega.

const val TASA_IVA = 0.19                 // IVA Chile, se suma sobre el total ya con descuento
const val UMBRAL_PIZZAS_DESCUENTO = 3     // descuento por volumen si hay MAS de 3 pizzas
const val DESCUENTO_VOLUMEN = 0.10
const val DESCUENTO_PROMOCION = 0.15      // descuento si el pedido cae en el periodo de promociones

const val PRECIO_EXTRA = 700.0            // por ingrediente extra y por pizza

// Los periodos salen de la lista de promociones.
val PERIODOS_PROMOCION: List<ClosedRange<Fecha>> get() = PROMOCIONES.map { it.desde..it.hasta }

// Resultado del calculo de un pedido: subtotal, porcentajes, descuento, impuestos y total.
data class DesglosePedido(
    val subtotal: Double,
    val porcentajeVolumen: Double,
    val porcentajePromocion: Double,
    val descuento: Double,
    val impuestos: Double,
    val total: Double
)

// Calcula el desglose de un pedido segun tamano, extras, descuento por volumen, promocion vigente e IVA.
fun calcularDesglose(
    productos: List<Producto>,
    fecha: Fecha,
    tamano: TamanoPizza = TamanoPizza.MEDIANA,
    extras: Int = 0
): DesglosePedido {
    val cantidadPizzas = productos.count { it.categoria == CategoriaProducto.PIZZA }
    // El tamano cambia el precio de las pizzas; cada extra se suma a cada pizza.
    val subtotal = productos.sumOf { if (it.categoria == CategoriaProducto.PIZZA) it.precio * tamano.factor else it.precio } +
        extras * PRECIO_EXTRA * cantidadPizzas

    val porcentajeVolumen = if (cantidadPizzas > UMBRAL_PIZZAS_DESCUENTO) DESCUENTO_VOLUMEN else 0.0
    val porcentajePromocion = if (PERIODOS_PROMOCION.any { fecha in it }) DESCUENTO_PROMOCION else 0.0

    val descuento = subtotal * (porcentajeVolumen + porcentajePromocion)
    val baseImponible = subtotal - descuento
    val impuestos = baseImponible * TASA_IVA
    return DesglosePedido(subtotal, porcentajeVolumen, porcentajePromocion, descuento, impuestos, baseImponible + impuestos)
}
