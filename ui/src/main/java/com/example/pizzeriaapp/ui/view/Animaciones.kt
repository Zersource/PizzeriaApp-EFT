package com.example.pizzeriaapp.ui.view

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

// Tiempos unicos para toda la app, asi las transiciones se ven consistentes.
const val FADE_SALIDA_MS = 300
const val FADE_ENTRADA_MS = 500

// Fade In: parte cuando termina el Fade Out anterior, para que las pantallas no se superpongan.
val entradaSuave: EnterTransition =
    fadeIn(animationSpec = tween(durationMillis = FADE_ENTRADA_MS, delayMillis = FADE_SALIDA_MS))

// Fade Out: mas corto que la entrada, para que la navegacion se sienta agil.
val salidaSuave: ExitTransition = fadeOut(animationSpec = tween(durationMillis = FADE_SALIDA_MS))
