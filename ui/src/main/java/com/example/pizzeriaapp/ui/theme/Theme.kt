package com.example.pizzeriaapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Verde80,
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF005138),
    onPrimaryContainer = VerdeClaro,
    secondary = Queso80,
    onSecondary = Color(0xFF3F2E00),
    secondaryContainer = Color(0xFF5B4300),
    onSecondaryContainer = QuesoClaro,
    tertiary = Salsa80,
    onTertiary = Color(0xFF690100),
    tertiaryContainer = Color(0xFF93000A),
    onTertiaryContainer = SalsaClara,
    background = FondoOscuro,
    onBackground = Color(0xFFE1E3DD),
    surface = FondoOscuro,
    onSurface = Color(0xFFE1E3DD),
    surfaceVariant = Color(0xFF414941),
    onSurfaceVariant = Color(0xFFC1C9BF),
    surfaceContainerLowest = Color(0xFF0C0F0D),
    surfaceContainerLow = Color(0xFF191D1A),
    surfaceContainer = Color(0xFF1D211E),
    surfaceContainerHigh = Color(0xFF282C28),
    surfaceContainerHighest = Color(0xFF323632),
    outline = Color(0xFF8B938A),
    outlineVariant = Color(0xFF414941)
)

private val LightColorScheme = lightColorScheme(
    primary = Verde40,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = Color(0xFF00241A),
    secondary = Queso40,
    onSecondary = Color.White,
    secondaryContainer = QuesoClaro,
    onSecondaryContainer = Color(0xFF251A00),
    tertiary = Salsa40,
    onTertiary = Color.White,
    tertiaryContainer = SalsaClara,
    onTertiaryContainer = Color(0xFF410002),
    background = FondoClaro,
    onBackground = Color(0xFF1A1C19),
    surface = FondoClaro,
    onSurface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFFDDE5DB),
    onSurfaceVariant = Color(0xFF414941),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF8F1),
    surfaceContainer = Color(0xFFF3F2E8),
    surfaceContainerHigh = Color(0xFFEDEFE4),
    surfaceContainerHighest = Color(0xFFE7EBE0),
    outline = Color(0xFF717970),
    outlineVariant = Color(0xFFC1C9BF)
)

// Tema de la aplicacion: colores verde, queso y salsa, claro u oscuro, y la barra de estado con buen contraste.
@Composable
fun PizzeriaAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // La barra de la app es clara en el tema claro: los iconos del sistema (hora, bateria) deben ser oscuros.
    val vista = LocalView.current
    if (!vista.isInEditMode) {
        SideEffect {
            val ventana = (vista.context as? Activity)?.window
            if (ventana != null) {
                WindowCompat.getInsetsController(ventana, vista).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}