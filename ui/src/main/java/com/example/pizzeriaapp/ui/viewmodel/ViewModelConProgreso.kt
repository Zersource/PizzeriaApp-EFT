package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Base comun de los ViewModel: publica el estado de carga y los avisos, y ejecuta las tareas en corrutinas.
abstract class ViewModelConProgreso : ViewModel() {

    private val _carga = MutableLiveData(EstadoCarga())
    val carga: LiveData<EstadoCarga> = _carga

    private val _aviso = MutableLiveData<Aviso?>(null)
    val aviso: LiveData<Aviso?> = _aviso

    // Mientras hay una carga en curso se ignoran nuevas acciones, para no cruzar estados.
    protected val cargando: Boolean
        get() = _carga.value?.activa == true

    // Muestra el progreso, ejecuta la tarea y lo oculta al terminar.
    // Si la tarea falla, avisa al usuario en vez de cerrar la app.
    protected fun ejecutarConProgreso(mensaje: String, pantallaCompleta: Boolean, tarea: suspend () -> Unit) {
        _carga.value = EstadoCarga(true, mensaje, pantallaCompleta)
        viewModelScope.launch {
            try {
                tarea()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mostrarAviso(e.message ?: "Error al procesar los datos.", true)
            } finally {
                _carga.value?.let { _carga.value = it.copy(activa = false) }
            }
        }
    }

    // Publica un mensaje para el usuario (error o exito).
    protected fun mostrarAviso(texto: String, esError: Boolean) {
        _aviso.value = Aviso(texto, esError)
    }

    // Oculta el mensaje actual.
    fun ocultarAviso() {
        _aviso.value = _aviso.value?.copy(visible = false)
    }
}
