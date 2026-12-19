package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.repository.RepositorioPedidos
import com.example.pizzeriaapp.datos.repository.RepositorioRepartidores
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

// Seguimiento: que pedidos lleva cada repartidor.
class RepartidoresViewModel(
    private val repartidores: RepositorioRepartidores,
    private val pedidos: RepositorioPedidos,
    private val prepararDatos: suspend () -> Unit
) : ViewModelConProgreso() {

    private val _lista = MutableLiveData<List<RepartidorUi>>(emptyList())
    val lista: LiveData<List<RepartidorUi>> = _lista

    init {
        viewModelScope.launch { pedidos.cambios.drop(1).collect { publicar() } }
    }

    // Carga los repartidores y sus pedidos con indicador de progreso.
    fun cargar() {
        if (cargando) return
        ejecutarConProgreso(Pantalla.REPARTIDORES.mensajeCarga, pantallaCompleta = true) {
            prepararDatos()
            publicar()
        }
    }

    // Publica a la vista el estado de cada repartidor (disponible o en ruta).
    private suspend fun publicar() {
        val enCamino = pedidos.obtenerActuales().filter { it.estado == EstadoPedido.EN_CAMINO }
        _lista.value = repartidores.obtenerTodos().map { repartidor ->
            val suyos = enCamino.filter { it.repartidor?.nombre == repartidor.nombre }
            RepartidorUi(
                nombre = repartidor.nombre,
                telefono = repartidor.telefono,
                estado = if (suyos.isEmpty()) "Disponible" else "En ruta (${suyos.size})",
                pedidos = suyos.map { "${it.id} - ${it.cliente.nombre} - ${it.direccion}" }
            )
        }
    }
}
