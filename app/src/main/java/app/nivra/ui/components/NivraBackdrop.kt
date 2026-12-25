package app.nivra.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.nivra.ui.theme.Nivra

@Composable
fun NivraBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = Nivra.colors
    val useGlass = Nivra.spec.useGlassBackdrop
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (useGlass) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0A142C),
                            Color(0xFF070B18),
                            Color(0xFF0B1024)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.glassGlowA.copy(alpha = 0.65f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.15f, h * 0.14f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.15f, h * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.glassGlowB.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.92f, h * 0.55f),
                        radius = w * 0.78f
                    ),
                    radius = w * 0.78f,
                    center = Offset(w * 0.92f, h * 0.55f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.primary.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.3f, h * 0.92f),
                        radius = w * 0.7f
                    ),
                    radius = w * 0.7f,
                    center = Offset(w * 0.3f, h * 0.92f)
                )
            }
        }
        content()
    }
}
