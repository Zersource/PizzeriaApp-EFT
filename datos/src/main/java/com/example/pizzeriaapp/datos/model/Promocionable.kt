package com.example.pizzeriaapp.datos.model

// Anotacion propia (semana 3). En Android se lee con reflection de Java, sin kotlin-reflect.
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Promocionable(val descripcion: String)

// Indica si el producto lleva la anotacion @Promocionable, es decir, si participa en las promociones.
fun esPromocionable(producto: Producto): Boolean =
    producto.javaClass.isAnnotationPresent(Promocionable::class.java)

// Lee el valor de la anotacion (null si el producto no es promocionable).
fun descripcionPromocion(producto: Producto): String? =
    producto.javaClass.getAnnotation(Promocionable::class.java)?.descripcion

// Durante el procesamiento de un pedido identifica los productos elegibles.
fun identificarPromocionables(productos: List<Producto>): List<Producto> =
    productos.filter { esPromocionable(it) }
