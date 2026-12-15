package id.ac.ub.kampusku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Terang = lightColorScheme(
    primary = Biru, onPrimary = Color.White,
    primaryContainer = BiruMuda, onPrimaryContainer = Biru,
    secondary = Biru, onSecondary = Color.White,
    secondaryContainer = BiruMuda, onSecondaryContainer = Biru,
    background = Kertas, onBackground = Tinta,
    surface = Kertas, onSurface = Tinta,
    surfaceVariant = BiruPucat, onSurfaceVariant = Abu,
    outline = Garis, outlineVariant = Garis,
    surfaceContainer = Color.White, surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color.White, surfaceContainerHighest = Color.White
)
private val Gelap = darkColorScheme(
    primary = Color(0xFFA9C4F5), onPrimary = Tinta,
    primaryContainer = Biru, onPrimaryContainer = BiruMuda,
    secondaryContainer = Biru, onSecondaryContainer = BiruMuda
)

@Composable
fun KampuskuTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) Gelap else Terang,
        shapes = Shapes(medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(16.dp)),
        typography = Typography,
        content = content
    )
}