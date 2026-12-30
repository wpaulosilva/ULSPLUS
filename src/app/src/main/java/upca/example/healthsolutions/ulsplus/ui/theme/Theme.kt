package upca.example.healthsolutions.ulsplus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = UlsGreen,
    onPrimary = Color.White,
    secondary = UlsYellow,
    onSecondary = UlsOnYellow,
    error = UlsRed,
    background = UlsLoginBackground,
    onBackground = UlsText,
    surface = Color.White,
    onSurface = UlsText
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
