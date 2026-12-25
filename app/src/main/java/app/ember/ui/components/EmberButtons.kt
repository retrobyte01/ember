package app.ember.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.ui.icons.EmberIcon
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.Ember

@Composable
fun EmberPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: EmberIconKind? = null,
    enabled: Boolean = true,
    containerColor: Color = Ember.colors.primary,
    contentColor: Color = Ember.colors.onPrimary
) {
    val shape = RoundedCornerShape(Ember.spec.buttonRadius)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(containerColor)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            EmberIcon(kind = icon, tint = contentColor, size = 18.dp)
            Box(Modifier.size(10.dp))
        }
        Text(
            text = text,
            fontFamily = InterFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = contentColor
        )
    }
}

@Composable
fun EmberSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: EmberIconKind? = null,
    tint: Color = Ember.colors.primary,
    outlined: Boolean = false
) {
    val spec = Ember.spec
    val colors = spec.colors
    val shape = RoundedCornerShape(spec.buttonRadius)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .then(
                if (outlined) Modifier
                    .background(colors.surface)
                    .border(BorderStroke(1.dp, colors.border), shape)
                else Modifier
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            EmberIcon(kind = icon, tint = tint, size = 18.dp)
            Box(Modifier.size(8.dp))
        }
        Text(
            text = text,
            fontFamily = InterFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = tint
        )
    }
}

@Composable
fun EmberFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDesc: String = "Add transaction or IOU"
) {
    val spec = Ember.spec
    val colors = spec.colors
    val shape = RoundedCornerShape(spec.fabRadius)
    Box(
        modifier = modifier
            .size(58.dp)
            .clip(shape)
            .background(colors.primary)
            .semantics { contentDescription = contentDesc }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        EmberIcon(
            kind = EmberIconKind.PLUS,
            tint = colors.onPrimary,
            size = 24.dp
        )
    }
}
