package app.ember.ui.icons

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.ui.theme.Ember
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.SilkscreenFont

// 11x9 original retro CRT terminal monitor silhouette for Ember
private val emberBotGrid = listOf(
    "....TTT....",
    ".TTTTTTTTT.",
    "TT.......TT",
    "TT.EE.EE.TT",
    "TT.EE.EE.TT",
    "TT.......TT",
    ".TTTTTTTTT.",
    ".....T.....",
    "...TTTTT..."
)

/**
 * Original pixel CRT terminal mascot for Ember.
 */
@Composable
fun EmberBotMascot(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    bodyColor: Color = Color(0xFFD97757),
    eyeColor: Color = Color(0xFFF4F1EA)
) {
    Canvas(modifier = modifier.size(size)) {
        val rows = emberBotGrid.size
        val cols = emberBotGrid[0].length
        val cellW = this.size.width / cols
        val cellH = (this.size.height * 0.84f) / rows
        val topOffset = this.size.height * 0.08f

        for (r in 0 until rows) {
            val row = emberBotGrid[r]
            for (c in 0 until cols) {
                val ch = row[c]
                if (ch != '.') {
                    drawRect(
                        color = if (ch == 'E') eyeColor else bodyColor,
                        topLeft = Offset(c * cellW, topOffset + r * cellH),
                        size = Size(cellW + 0.35f, cellH + 0.35f)
                    )
                }
            }
        }
    }
}

@Composable
fun EmberLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val spec = Ember.spec
    val colors = spec.colors
    val eyeTint = when {
        spec.isCliTheme -> colors.textPrimary
        spec.isExpressive -> colors.onPrimaryContainer
        else -> colors.secondary
    }
    EmberBotMascot(
        modifier = modifier,
        size = size,
        bodyColor = colors.primary,
        eyeColor = eyeTint
    )
}

@Composable
fun EmberWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    logoSize: Dp = 26.dp
) {
    val spec = Ember.spec
    val colors = spec.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EmberLogoMark(size = logoSize)
        if (spec.isCliTheme) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = colors.primary, fontWeight = FontWeight.Bold)) {
                        append("> ")
                    }
                    withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.Bold)) {
                        append("ember")
                    }
                },
                fontFamily = JetBrainsMonoFont,
                fontSize = fontSize,
                letterSpacing = 0.5.sp
            )
        } else {
            Text(
                text = if (spec.usePixelBrandFont) "EMBER" else "Ember",
                fontFamily = if (spec.usePixelBrandFont) SilkscreenFont else InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                letterSpacing = if (spec.usePixelBrandFont) 2.sp else (-0.4).sp,
                color = colors.textPrimary
            )
        }
    }
}
