package com.example.appmcmovilcare_castillo_farias.ui.theme

import com.example.appmcmovilcare_castillo_farias.data.model.*
import com.example.appmcmovilcare_castillo_farias.data.remote.*
import com.example.appmcmovilcare_castillo_farias.repository.*

import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Paleta para el modo oscuro.
private val DarkColorScheme =
    darkColorScheme(primary = Color(0xFFABC8FF), secondary = Color(0xFFBCC9DB), tertiary = Color(0xFF92D6CC), background = Color(0xFF101827), surface = Color(0xFF192537), surfaceVariant = Color(0xFF25354B), primaryContainer = Color(0xFF263F65), onPrimaryContainer = Color(0xFFDCE8FF))

// Paleta para el modo claro.
private val LightColorScheme =
    lightColorScheme(
        primary = Color(0xFF145BCD),
        onPrimary = Color.White,

        primaryContainer = Color(0xFFDCEAFF),
        onPrimaryContainer = Color(0xFF0C326D),

        secondary = Color(0xFF345578),
        onSecondary = Color.White,

        secondaryContainer = Color(0xFFE0ECFA),
        onSecondaryContainer = Color(0xFF123B70),

        tertiary = Color(0xFF087E89),
        tertiaryContainer = Color(0xFFD7F3F4),

        background = Color(0xFFEDF3FA),
        onBackground = Color(0xFF10233F),

        surface = Color.White,
        onSurface = Color(0xFF10233F),

        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFF8FAFE),
        surfaceContainer = Color(0xFFF1F5FC),
        surfaceContainerHigh = Color(0xFFE5EDF9),
        surfaceContainerHighest = Color(0xFFDCE7F6),

        surfaceVariant = Color(0xFFE1EAF7),
        onSurfaceVariant = Color(0xFF52647A),

        outline = Color(0xFF8295AF),
        outlineVariant = Color(0xFFD2DFEF),

        error = Color(0xFFB42318),
        onError = Color.White,
        errorContainer = Color(0xFFFEE4E2),
        onErrorContainer = Color(0xFF912018)
    )
@Composable
fun AppMCmovilCare_Castillo_FariasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Usa por defecto la paleta de MCmovil Care.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current

                if (darkTheme) {
                    dynamicDarkColorScheme(context)
                } else {
                    dynamicLightColorScheme(context)
                }
            }

            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(colorScheme = colorScheme, typography = Typography, shapes = Shapes(small = RoundedCornerShape(10.dp), medium = RoundedCornerShape(16.dp), large = RoundedCornerShape(24.dp)), content = content)
}
