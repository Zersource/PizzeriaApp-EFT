package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.datos.model.EstadoPedido
import com.example.pizzeriaapp.datos.model.EstadoPizzeria
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.Sesion
import com.example.pizzeriaapp.datos.model.promocionesVigentes
import com.example.pizzeriaapp.datos.repository.RepositorioClientes
import com.example.pizzeriaapp.datos.repository.RepositorioPedidos
import com.example.pizzeriaapp.datos.repository.leerEstado
import com.example.pizzeriaapp.utilidades.Fecha

// Pantalla de inicio: resumen de la pizzeria (personal) o de los pedidos propios (cliente), mas promociones.
class MainViewModel(
    private val clientes: RepositorioClientes,
    private val pedidos: RepositorioPedidos,
    private val sesion: Sesion,
    prepararDatos: suspend () -> Unit,
    private val hoy: () -> Fecha = { Fecha.hoy() }
) : ViewModelConProgreso() {

    private val _resumen = MutableLiveData(mensajeResumen(EstadoPizzeria()))
    val resumen: LiveData<String> = _resumen

    private val _inicio = MutableLiveData(InicioUi())
    val inicio: LiveData<InicioUi> = _inicio

    // Aviso de una sola vez: el cliente que entra y tiene promociones vigentes recibe una notificacion.
    private val _promocionParaAvisar = MutableLiveData<String?>(null)
    val promocionParaAvisar: LiveData<String?> = _promocionParaAvisar

    init {
        ejecutarConProgreso("Cargando datos...", pantallaCompleta = true) {
            prepararDatos()
            actualizarResumen()
        }
    }

    // Vuelve a pedir los datos y recalcula el resumen.
    fun generarResumen() {
        if (cargando) return
        ejecutarConProgreso(Pantalla.INICIO.mensajeCarga, pantallaCompleta = true) { actualizarResumen() }
    }

    // La actividad ya mostro el aviso de promocion; se limpia para no repetirlo.
    fun promocionAtendida() {
        _promocionParaAvisar.value = null
    }

    // Calcula el resumen del inicio y decide si hay que avisar una promocion al cliente.
    private suspend fun actualizarResumen() {
        val cuenta = sesion.cuenta
        val promos = promocionesVigentes(hoy())
        if (cuenta?.rol == Rol.CLIENTE) {
            val suyos = pedidos.obtenerActuales().filter { it.cliente.nombre.equals(cuenta.cliente, ignoreCase = true) }
            val enCurso = suyos.count { it.estado == EstadoPedido.EN_PREPARACION || it.estado == EstadoPedido.EN_CAMINO }
            _resumen.value = "Tus pedidos: ${suyos.size}\nEn curso: $enCurso\n" +
                "\u00DAltimo estado: ${suyos.lastOrNull()?.estado?.etiqueta ?: "sin pedidos"}"
            if (promos.isNotEmpty() && !sesion.promocionAvisada) {
                sesion.promocionAvisada = true
                _promocionParaAvisar.value = promos.joinToString("\n") { "${it.nombre}: ${it.mensaje}" }
            }
        } else {
            _resumen.value = mensajeResumen(leerEstado(clientes, pedidos))
        }
        _inicio.value = InicioUi(
            saludo = cuenta?.let { "Hola, ${it.usuario}" } ?: "",
            rol = cuenta?.rol,
            promociones = promos.map { "${it.nombre}: ${it.mensaje}" }
        )
    }
}
