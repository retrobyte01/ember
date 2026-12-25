package app.nivra.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra

@Composable
fun NivraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    prefix: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    largeAmountStyle: Boolean = false
) {
    val spec = Nivra.spec
    val colors = spec.colors
    val shape = RoundedCornerShape(if (spec.isExpressive) 20.dp else spec.buttonRadius.coerceAtMost(18.dp))
    val borderColor = if (error != null) colors.expense else colors.border

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = if (spec.isExpressive) label else label.uppercase(),
            fontFamily = if (spec.isExpressive) InterFont else JetBrainsMonoFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (spec.isExpressive) 12.sp else 11.sp,
            letterSpacing = if (spec.isExpressive) 0.2.sp else 1.sp,
            color = if (error != null) colors.expense else colors.textMuted
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    when {
                        spec.useGlassBackdrop -> colors.surfaceElevated.copy(alpha = 0.25f)
                        spec.isExpressive -> colors.surfaceElevated
                        else -> colors.surface
                    }
                )
                .then(
                    if (!spec.isExpressive || error != null) Modifier.border(BorderStroke(1.dp, borderColor), shape)
                    else Modifier
                )
                .padding(horizontal = 16.dp, vertical = if (largeAmountStyle) 18.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (prefix != null) {
                Text(
                    text = prefix,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (largeAmountStyle) 28.sp else 16.sp,
                    color = colors.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontFamily = InterFont,
                        fontWeight = if (largeAmountStyle) FontWeight.Bold else FontWeight.Normal,
                        fontSize = if (largeAmountStyle) 28.sp else 15.sp,
                        color = colors.textMuted
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    cursorBrush = SolidColor(colors.primary),
                    textStyle = TextStyle(
                        fontFamily = InterFont,
                        fontWeight = if (largeAmountStyle) FontWeight.Bold else FontWeight.Medium,
                        fontSize = if (largeAmountStyle) 28.sp else 15.sp,
                        color = colors.textPrimary,
                        fontFeatureSettings = if (largeAmountStyle) "tnum" else null
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (error != null) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = error,
                fontFamily = InterFont,
                fontSize = 12.sp,
                color = colors.expense
            )
        }
    }
}

@Composable
fun NivraChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = Nivra.colors.primary,
    leadingDotColor: Color? = null
) {
    val spec = Nivra.spec
    val colors = spec.colors
    val shape = RoundedCornerShape(if (spec.isExpressive) (if (selected) 999.dp else 14.dp) else spec.chipRadius)
    val bg by animateColorAsState(
        targetValue = when {
            selected && spec.isExpressive -> colors.primaryContainer
            selected -> accentColor.copy(alpha = 0.18f)
            spec.isExpressive -> colors.surfaceElevated
            spec.useGlassBackdrop -> colors.surfaceElevated.copy(alpha = 0.18f)
            else -> colors.surface
        },
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "chipBg"
    )
    val textColor = when {
        selected && spec.isExpressive -> colors.onPrimaryContainer
        selected -> accentColor
        else -> colors.textSecondary
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .then(
                if (!spec.isExpressive) {
                    Modifier.border(BorderStroke(1.dp, if (selected) accentColor else colors.border), shape)
                } else Modifier
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (leadingDotColor != null) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(if (spec.isExpressive) 999.dp else 2.dp))
                    .background(leadingDotColor)
            )
        }
        Text(
            text = label,
            fontFamily = InterFont,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun NivraStatusBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val spec = Nivra.spec
    val shape = RoundedCornerShape(if (spec.isExpressive) 999.dp else 8.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.16f))
            .then(
                if (!spec.isExpressive) Modifier.border(BorderStroke(1.dp, color.copy(alpha = 0.45f)), shape)
                else Modifier
            )
            .padding(horizontal = 9.dp, vertical = 3.dp)
    ) {
        Text(
            text = if (spec.isExpressive) label else label.uppercase(),
            fontFamily = if (spec.isExpressive) InterFont else JetBrainsMonoFont,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = if (spec.isExpressive) 0.2.sp else 0.6.sp,
            color = color
        )
    }
}
