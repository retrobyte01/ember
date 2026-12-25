package app.nivra.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.ui.icons.ClaudeCrabMascot
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.ExpressiveCookieShape
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.Nivra

@Composable
fun EmptyState(
    icon: NivraIconKind,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val spec = Nivra.spec
    val colors = spec.colors
    val iconBoxShape = if (spec.isExpressive) ExpressiveCookieShape(lobes = 8) else RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(iconBoxShape)
                .background(colors.surfaceElevated)
                .then(
                    if (spec.borderWidth > 0.dp) {
                        Modifier.border(BorderStroke(1.dp, colors.border), iconBoxShape)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (spec.isClaudeCode) {
                ClaudeCrabMascot(
                    size = 34.dp,
                    bodyColor = colors.primary,
                    eyeColor = colors.background
                )
            } else {
                NivraIcon(kind = icon, tint = colors.textPrimary, size = 28.dp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            fontFamily = InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            fontFamily = InterFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(22.dp))
            NivraPrimaryButton(
                text = actionLabel,
                onClick = onAction,
                icon = NivraIconKind.PLUS
            )
        }
    }
}
