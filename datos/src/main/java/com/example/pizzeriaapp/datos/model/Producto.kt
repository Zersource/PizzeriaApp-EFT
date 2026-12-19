package com.example.pizzeriaapp.datos.model

// Producto y sus tipos: pizza, bebida, ingrediente y combo.

// Categorias del catalogo, usadas para filtrar.
enum class CategoriaProducto(val etiqueta: String) {
    PIZZA("Pizza"),
    BEBIDA("Bebida"),
    INGREDIENTE("Ingrediente"),
    COMBO("Combo")
}

// Producto con nombre, categoria y precio; los tipos concretos heredan de esta clase.
open class Producto(
    val nombre: String,
    val categoria: CategoriaProducto,
    val precio: Double
) {
    init {
        require(nombre.isNotBlank()) { "El nombre del producto no puede estar vacio." }
        require(precio > 0) { "El precio de '$nombre' debe ser mayor que 0 (se recibio $precio)." }
    }

    // Dos productos son el mismo si tienen igual nombre y categoria (el precio no cuenta).
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Producto) return false
        return nombre.trim().equals(other.nombre.trim(), ignoreCase = true) && categoria == other.categoria
    }

    // Debe usar los mismos atributos que equals(), para que HashSet y HashMap funcionen bien.
    override fun hashCode(): Int = 31 * nombre.trim().lowercase().hashCode() + categoria.hashCode()

    override fun toString(): String = "${categoria.etiqueta} $nombre"
}

// Pizza del catalogo.
@Promocionable("Pizza elegible para promociones")
class Pizza(nombre: String, precio: Double) : Producto(nombre, CategoriaProducto.PIZZA, precio)

// Bebida del catalogo.
class Bebida(nombre: String, precio: Double) : Producto(nombre, CategoriaProducto.BEBIDA, precio)

// Ingrediente extra.
class Ingrediente(nombre: String, precio: Double) : Producto(nombre, CategoriaProducto.INGREDIENTE, precio)

// Combo formado por varios productos.
@Promocionable("Combo elegible para promociones")
class Combo(nombre: String, precio: Double, val contenido: List<Producto>) :
    Producto(nombre, CategoriaProducto.COMBO, precio)
