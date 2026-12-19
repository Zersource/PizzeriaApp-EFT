package com.example.pizzeriaapp.ui.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.ui.viewmodel.Aviso
import com.example.pizzeriaapp.ui.viewmodel.EstadoCarga
import com.example.pizzeriaapp.ui.viewmodel.Pantalla

// Estructura comun de todas las actividades: barra con menu, progreso, avisos y contenido.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PantallaBase(
    pantalla: Pantalla,
    carga: EstadoCarga,
    aviso: Aviso?,
    onNavegar: (Pantalla) -> Unit,
    menu: List<Pantalla> = emptyList(),
    onCerrarSesion: (() -> Unit)? = null,
    titulo: String? = null,
    contenido: @Composable () -> Unit
) {
    val cargandoPantalla = carga.activa && carga.pantallaCompleta
    val entrada = remember { MutableTransitionState(false) }
    entrada.targetState = !cargandoPantalla

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            BarraSuperior(
                actual = pantalla, opciones = menu, habilitada = !carga.activa,
                onSeleccionar = onNavegar, onCerrarSesion = onCerrarSesion, titulo = titulo
            )
        }
    ) { innerPadding ->
        // imePadding deja espacio para el teclado.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            AnimatedVisibility(
                visible = carga.activa && !carga.pantallaCompleta,
                enter = fadeIn(tween(FADE_SALIDA_MS)) + expandVertically(tween(FADE_SALIDA_MS)),
                exit = salidaSuave + shrinkVertically(tween(FADE_SALIDA_MS))
            ) {
                CargaBarra(carga.mensaje)
            }
            AnimatedVisibility(
                visible = aviso?.visible == true,
                enter = fadeIn(tween(FADE_ENTRADA_MS)) + expandVertically(tween(FADE_SALIDA_MS)),
                exit = salidaSuave + shrinkVertically(tween(FADE_SALIDA_MS))
            ) {
                aviso?.let { TextoAviso(it, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) }
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = cargandoPantalla, enter = entradaSuave, exit = salidaSuave
                ) {
                    CargaPantalla(carga.mensaje)
                }
                androidx.compose.animation.AnimatedVisibility(
                    visibleState = entrada, enter = entradaSuave, exit = salidaSuave
                ) {
                    contenido()
                }
            }
        }
    }
}
