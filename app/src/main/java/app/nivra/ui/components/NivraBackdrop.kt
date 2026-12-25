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
    val spec = Nivra.spec
    val colors = spec.colors
    val isLight = spec.isLightAppearance

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (spec.useGlassBackdrop) {
            // Luminous iOS 26 style aurora bokeh mesh so real Haze blur catches rich color shifts
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val baseTop = if (isLight) Color(0xFFF3F6FB) else Color(0xFF0A0C14)
                val baseMid = if (isLight) Color(0xFFEAEEF6) else Color(0xFF07080D)
                val baseBot = if (isLight) Color(0xFFF1F4F9) else Color(0xFF0B0D15)

                drawRect(
                    brush = Brush.verticalGradient(listOf(baseTop, baseMid, baseBot))
                )

                // Top-left sky / cobalt bokeh orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.glassGlowA.copy(alpha = if (isLight) 0.58f else 0.72f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.12f, h * 0.10f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.12f, h * 0.10f)
                )

                // Mid-right orchid / violet bokeh orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.glassGlowB.copy(alpha = if (isLight) 0.52f else 0.65f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.92f, h * 0.42f),
                        radius = w * 0.78f
                    ),
                    radius = w * 0.78f,
                    center = Offset(w * 0.92f, h * 0.42f)
                )

                // Lower-left mint / teal bokeh orb behind the floating capsule tab bar
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.glassGlowC.copy(alpha = if (isLight) 0.54f else 0.58f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.22f, h * 0.88f),
                        radius = w * 0.82f
                    ),
                    radius = w * 0.82f,
                    center = Offset(w * 0.22f, h * 0.88f)
                )

                // Bottom-right warm/blue counterbalance orb for floating capsule refraction
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            (if (isLight) Color(0xFFFFD6BD) else Color(0xFF283E91))
                                .copy(alpha = if (isLight) 0.48f else 0.42f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.85f, h * 0.92f),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(w * 0.85f, h * 0.92f)
                )
            }
        }
        content()
    }
}
