package upca.example.healthsolutions.ulsplus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// A app usa sempre as cores da ULS+ (sem cores dinâmicas nem tema escuro),
// para manter o contraste pedido nos requisitos de acessibilidade.
private val LightColorScheme = lightColorScheme(
    primary = UlsGreen,
    onPrimary = Color.White,
    primaryContainer = UlsGreenContainer,
    onPrimaryContainer = UlsGreen,
    secondary = UlsGreenLight,
    onSecondary = Color.White,
    background = UlsMint,
    onBackground = UlsText,
    surface = Color.White,
    onSurface = UlsText,
    onSurfaceVariant = UlsTextSecondary,
    outline = UlsBorder,
    error = UlsRed,
    onError = Color.White,
)

@Composable
fun ULSPLUSTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
