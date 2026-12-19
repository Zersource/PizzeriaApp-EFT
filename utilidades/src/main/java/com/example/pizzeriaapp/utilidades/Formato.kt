package com.example.pizzeriaapp.utilidades

import java.util.Locale
import kotlin.math.abs

// Formato de pesos chilenos: $22.610
fun formatoPesos(monto: Double): String {
    val signo = if (monto < 0) "-" else ""
    return signo + "\$" + String.format(Locale.forLanguageTag("es-CL"), "%,.0f", abs(monto))
}
