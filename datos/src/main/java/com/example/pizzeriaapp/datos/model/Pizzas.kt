package com.example.pizzeriaapp.datos.model

// Tamano de la pizza: el factor multiplica el precio de las pizzas del pedido.
enum class TamanoPizza(val etiqueta: String, val factor: Double) {
    PERSONAL("Personal", 0.8),
    MEDIANA("Mediana", 1.0),
    FAMILIAR("Familiar", 1.4)
}

// Ingredientes extra que se pueden sumar a cada pizza del pedido (precio fijo por ingrediente).
val EXTRAS_DISPONIBLES: List<String> = listOf("Queso extra", "Champi\u00F1ones", "Aceitunas", "Jam\u00F3n", "Cebolla")
