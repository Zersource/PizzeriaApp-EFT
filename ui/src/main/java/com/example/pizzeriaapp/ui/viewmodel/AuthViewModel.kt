package com.example.pizzeriaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.pizzeriaapp.datos.model.Rol
import com.example.pizzeriaapp.datos.model.Sesion
import com.example.pizzeriaapp.datos.repository.ServicioAuth
import com.example.pizzeriaapp.utilidades.Resultado

// Pantalla de acceso: iniciar sesion y recuperar la contrasena con la pregunta de seguridad.
class AuthViewModel(
    private val auth: ServicioAuth,
    private val sesion: Sesion,
    private val prepararDatos: suspend () -> Unit
) : ViewModelConProgreso() {

    private val _modo = MutableLiveData(ModoAcceso.ENTRAR)
    val modo: LiveData<ModoAcceso> = _modo

    private val _pregunta = MutableLiveData("")
    val pregunta: LiveData<String> = _pregunta

    // Aviso de una sola vez para la Activity: la sesion se abrio y hay que pasar al inicio.
    private val _ingreso = MutableLiveData<Rol?>(null)
    val ingreso: LiveData<Rol?> = _ingreso

    // Si ya hay sesion abierta (por ejemplo al girar la pantalla) se pasa directo al inicio.
    fun hayEmpleadoConSesion(): Boolean = sesion.cuenta != null

    // Inicia sesion con usuario y clave; si es correcto avisa a la actividad para entrar.
    fun iniciarSesion(usuario: String, clave: String) {
        if (cargando) return
        if (usuario.isBlank() || clave.isEmpty()) {
            mostrarAviso("Ingresa tu usuario y tu contrase\u00F1a.", true)
            return
        }
        ocultarAviso()
        ejecutarConProgreso("Verificando...", pantallaCompleta = false) {
            prepararDatos()
            when (val resultado = auth.iniciarSesion(usuario, clave)) {
                is Resultado.Exito -> {
                    sesion.abrir(resultado.valor)
                    _ingreso.value = resultado.valor.rol
                }
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    // La actividad ya atendio el ingreso; se limpia para no repetirlo al girar la pantalla.
    fun ingresoAtendido() {
        _ingreso.value = null
    }

    // Paso 1: mostrar la pregunta de seguridad de esa cuenta.
    fun buscarPregunta(usuario: String) {
        if (cargando) return
        if (usuario.isBlank()) {
            mostrarAviso("Escribe tu usuario para recuperar la contrase\u00F1a.", true)
            return
        }
        ocultarAviso()
        ejecutarConProgreso("Buscando cuenta...", pantallaCompleta = false) {
            prepararDatos()
            when (val resultado = auth.preguntaDe(usuario)) {
                is Resultado.Exito -> {
                    _pregunta.value = resultado.valor
                    _modo.value = ModoAcceso.NUEVA_CLAVE
                }
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    // Paso 2: respuesta + clave nueva (escrita dos veces).
    fun restablecer(usuario: String, respuesta: String, nueva: String, repetida: String) {
        if (cargando) return
        if (respuesta.isBlank()) {
            mostrarAviso("Responde la pregunta de seguridad.", true)
            return
        }
        if (nueva != repetida) {
            mostrarAviso("Las contrase\u00F1as nuevas no coinciden.", true)
            return
        }
        ocultarAviso()
        ejecutarConProgreso("Guardando contrase\u00F1a...", pantallaCompleta = false) {
            when (val resultado = auth.restablecer(usuario, respuesta, nueva)) {
                is Resultado.Exito -> {
                    _modo.value = ModoAcceso.ENTRAR
                    mostrarAviso("Contrase\u00F1a actualizada. Ya puedes iniciar sesi\u00F3n.", false)
                }
                is Resultado.Error -> mostrarAviso(resultado.mensaje, true)
            }
        }
    }

    // Pasa a la pantalla de recuperar contrasena.
    fun irARecuperar() {
        ocultarAviso()
        _modo.value = ModoAcceso.PREGUNTA
    }

    // Vuelve a la pantalla de acceso.
    fun volverAEntrar() {
        ocultarAviso()
        _modo.value = ModoAcceso.ENTRAR
    }
}
