package presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta de azules - Modo Claro
private val Blue10  = Color(0xFF001F4D)
private val Blue20  = Color(0xFF003580)
private val Blue40  = Color(0xFF1A6FD4)
private val Blue80  = Color(0xFF99C2FF)
private val Blue90  = Color(0xFFCCE0FF)
private val Blue95  = Color(0xFFE5F0FF)

private val BlueGrey30 = Color(0xFF3A5068)
private val BlueGrey80 = Color(0xFFB0C8DD)
private val BlueGrey90 = Color(0xFFD6E4EF)

private val Error40 = Color(0xFFBA1A1A)
private val Error80 = Color(0xFFFFB4AB)
private val Error90 = Color(0xFFFFDAD6)

// Paleta de azules - Modo Oscuro
private val DarkBlue20  = Color(0xFF003580)
private val DarkBlue30  = Color(0xFF0050B3)
private val DarkBlue90  = Color(0xFFCCE0FF)
private val DarkBlueGrey20 = Color(0xFF2A3D52)
private val DarkBlueGrey80 = Color(0xFFB0C8DD)
private val DarkSurface  = Color(0xFF1A2027)
private val DarkBackground = Color(0xFF111820)
private val DarkSurfaceContainer = Color(0xFF1E2D3D)
private val DarkSurfaceVariant = Color(0xFF1F3048)

private val AppLightColorScheme = lightColorScheme(
    primary            = Blue40,
    onPrimary          = Color.White,
    primaryContainer   = Blue90,
    onPrimaryContainer = Blue10,

    secondary            = BlueGrey30,
    onSecondary          = Color.White,
    secondaryContainer   = BlueGrey90,
    onSecondaryContainer = Blue10,

    tertiary            = Blue20,
    onTertiary          = Color.White,
    tertiaryContainer   = Blue95,
    onTertiaryContainer = Blue10,

    error            = Error40,
    onError          = Color.White,
    errorContainer   = Error90,
    onErrorContainer = Color(0xFF410002),

    background         = Color(0xFFF5F9FF),
    onBackground       = Color(0xFF1A1C1E),
    surface            = Color(0xFFF5F9FF),
    onSurface          = Color(0xFF1A1C1E),
    surfaceVariant     = Blue95,
    onSurfaceVariant   = BlueGrey30,
    surfaceContainer   = Blue90,
    outline            = BlueGrey80,
)

private val AppDarkColorScheme = darkColorScheme(
    primary            = Blue80,
    onPrimary          = DarkBlue20,
    primaryContainer   = DarkBlue30,
    onPrimaryContainer = DarkBlue90,

    secondary            = DarkBlueGrey80,
    onSecondary          = DarkBlueGrey20,
    secondaryContainer   = DarkBlueGrey20,
    onSecondaryContainer = DarkBlueGrey80,

    tertiary            = Blue80,
    onTertiary          = DarkBlue20,
    tertiaryContainer   = DarkBlue20,
    onTertiaryContainer = DarkBlue90,

    error            = Error80,
    onError          = Color(0xFF690005),
    errorContainer   = Color(0xFF93000A),
    onErrorContainer = Error90,

    background         = DarkBackground,
    onBackground       = Color(0xFFE2E6EC),
    surface            = DarkSurface,
    onSurface          = Color(0xFFE2E6EC),
    surfaceVariant     = DarkSurfaceVariant,
    onSurfaceVariant   = DarkBlueGrey80,
    surfaceContainer   = DarkSurfaceContainer,
    outline            = Color(0xFF4A6580),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) AppDarkColorScheme else AppLightColorScheme,
        content = content,
    )
}

