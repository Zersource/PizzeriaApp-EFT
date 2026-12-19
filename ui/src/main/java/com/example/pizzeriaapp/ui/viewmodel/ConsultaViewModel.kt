package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.datos.model.descripcionPromocion
import com.example.pizzeriaapp.datos.repository.RepositorioProductos
import com.example.pizzeriaapp.utilidades.formatoPesos

// Consulta del catalogo de productos, organizado por categorias.
class ConsultaViewModel(private val repositorio: RepositorioProductos) : ViewModelConProgreso() {

    private val _estado = MutableLiveData(CatalogoUiState())
    val estado: LiveData<CatalogoUiState> = _estado

    private var todos: List<ProductoUi> = emptyList()

    // Carga el catalogo de productos con indicador de progreso.
    fun cargar() {
        if (cargando) return
        ejecutarConProgreso(Pantalla.PRODUCTOS.mensajeCarga, pantallaCompleta = true) {
            todos = repositorio.obtenerTodos().map {
                ProductoUi(
                    nombre = it.nombre,
                    detalle = "${it.categoria.etiqueta} - ${formatoPesos(it.precio)}",
                    promocion = descripcionPromocion(it),
                    categoria = it.categoria.etiqueta
                )
            }
            publicar(null)
        }
    }

    // Muestra solo los productos de la categoria (null = todos).
    fun filtrarPorCategoria(categoria: String?) = publicar(categoria)

    // Publica a la vista la lista filtrada y las categorias disponibles.
    private fun publicar(categoria: String?) {
        _estado.value = CatalogoUiState(
            productos = todos.filter { categoria == null || it.categoria == categoria },
            categorias = todos.map { it.categoria }.distinct(),
            categoria = categoria,
            total = todos.size
        )
    }
}
