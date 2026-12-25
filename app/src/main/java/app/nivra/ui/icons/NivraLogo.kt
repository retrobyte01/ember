package app.nivra.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.SilkscreenFont

@Composable
fun NivraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val primary = Nivra.colors.primary
    val secondary = Nivra.colors.secondary
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Cyan speed streaks echoing futuristic utility mark
        drawRect(secondary, Offset(0f, h * 0.28f), Size(w * 0.22f, h * 0.08f))
        drawRect(secondary, Offset(w * 0.04f, h * 0.46f), Size(w * 0.18f, h * 0.08f))
        drawRect(secondary, Offset(w * 0.08f, h * 0.64f), Size(w * 0.14f, h * 0.08f))

        // Geometric N emblem in primary acid lime
        drawRect(primary, Offset(w * 0.28f, h * 0.14f), Size(w * 0.15f, h * 0.72f))
        drawRect(primary, Offset(w * 0.76f, h * 0.14f), Size(w * 0.15f, h * 0.72f))
        val diag = Path().apply {
            moveTo(w * 0.43f, h * 0.14f)
            lineTo(w * 0.76f, h * 0.62f)
            lineTo(w * 0.76f, h * 0.86f)
            lineTo(w * 0.43f, h * 0.38f)
            close()
        }
        drawPath(diag, primary)

        // Cyan accent pixel cap
        drawRect(secondary, Offset(w * 0.76f, h * 0.14f), Size(w * 0.15f, h * 0.15f))
    }
}

@Composable
fun NivraWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    logoSize: Dp = 26.dp
) {
    val usePixel = Nivra.spec.usePixelBrandFont
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NivraLogoMark(size = logoSize)
        Text(
            text = if (usePixel) "NIVRA" else "Nivra",
            fontFamily = if (usePixel) SilkscreenFont else InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            letterSpacing = if (usePixel) 2.sp else (-0.4).sp,
            color = Nivra.colors.textPrimary
        )
    }
}
