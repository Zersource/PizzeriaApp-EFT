package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.datos.model.RegistroActividad
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.Sesion
import com.example.pizzeriaapp.datos.model.filtrarHistorial
import com.example.pizzeriaapp.datos.repository.RepositorioHistorial
import com.example.pizzeriaapp.datos.repository.RepositorioPedidos
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Historial de actividad. El personal ve todo; el cliente solo lo de sus pedidos.
class HistorialViewModel(
    private val historial: RepositorioHistorial,
    private val pedidos: RepositorioPedidos,
    private val sesion: Sesion,
    private val prepararDatos: suspend () -> Unit,
    private val formatoHora: (Long) -> String = ::horaLegible
) : ViewModelConProgreso() {

    private val _estado = MutableLiveData(HistorialUiState())
    val estado: LiveData<HistorialUiState> = _estado

    private var texto = ""

    init {
        // Cada cambio en un pedido agrega una linea: la pantalla abierta se actualiza sola.
        viewModelScope.launch { pedidos.cambios.drop(1).collect { publicar() } }
    }

    // Carga el historial con indicador de progreso.
    fun cargar() {
        if (cargando) return
        ejecutarConProgreso(Pantalla.HISTORIAL.mensajeCarga, pantallaCompleta = true) {
            prepararDatos()
            publicar()
        }
    }

    // Filtra el historial por el texto buscado.
    fun buscar(nuevo: String) {
        texto = nuevo
        viewModelScope.launch { publicar() }
    }

    // El personal puede dejar una nota sobre un pedido (por ejemplo "el cliente pidio llamar antes").
    fun agregarNota(pedidoId: String, nota: String) {
        if (cargando) return
        if (sesion.cuenta?.rol != Rol.PERSONAL) {
            mostrarAviso("Solo el personal puede agregar notas.", true)
            return
        }
        if (nota.isBlank()) {
            mostrarAviso("Escribe la nota.", true)
            return
        }
        viewModelScope.launch {
            val pedido = pedidos.buscar(pedidoId.trim().uppercase())
            if (pedido == null) {
                mostrarAviso("No existe el pedido ${pedidoId.trim()}.", true)
                return@launch
            }
            historial.anotar(pedido.id, pedido.cliente.nombre, sesion.usuario ?: "Sistema", "Nota: ${nota.trim()}")
            publicar()
            mostrarAviso("Nota agregada al pedido ${pedido.id}.", false)
        }
    }

    // Publica a la vista el historial que corresponde al usuario (el cliente ve solo el suyo).
    private suspend fun publicar() {
        val cuenta = sesion.cuenta
        val propios = historial.obtenerActuales().filter { registro ->
            when (cuenta?.rol) {
                Rol.PERSONAL -> true
                Rol.CLIENTE -> registro.cliente.equals(cuenta.cliente, ignoreCase = true)
                null -> false
            }
        }
        _estado.value = HistorialUiState(
            registros = propios.filtrarHistorial(texto).map { it.aVista() },
            total = propios.size,
            texto = texto
        )
    }

    // Convierte un registro del modelo en el que ve la pantalla.
    private fun RegistroActividad.aVista() = RegistroUi(pedidoId, cliente, usuario, this.texto, formatoHora(marca))
}

// Da formato dia-mes hora:minuto a una marca de tiempo.
fun horaLegible(marca: Long): String = SimpleDateFormat("dd-MM HH:mm", Locale.US).format(Date(marca))
