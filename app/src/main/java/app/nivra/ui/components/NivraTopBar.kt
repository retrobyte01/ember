package app.nivra.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.icons.NivraWordmark
import app.nivra.ui.theme.Nivra

@Composable
fun NivraTopBar(
    modifier: Modifier = Modifier,
    titleContent: @Composable () -> Unit = { NivraWordmark() },
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = Nivra.colors
    val spec = Nivra.spec
    val barBg = when {
        spec.useGlassBackdrop -> colors.background.copy(alpha = 0.55f)
        spec.isExpressive -> colors.background
        else -> colors.chromeBackground
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(barBg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (spec.isExpressive) 66.dp else 60.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(contentAlignment = Alignment.CenterStart) {
                titleContent()
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (spec.isExpressive) 8.dp else 4.dp),
                content = actions
            )
        }
        if (!spec.isExpressive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.border.copy(alpha = if (spec.useGlassBackdrop) 0.5f else 1f))
            )
        }
    }
}

@Composable
fun TopBarIconAction(
    icon: NivraIconKind,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Nivra.colors.textPrimary
) {
    val spec = Nivra.spec
    val colors = spec.colors
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(if (spec.isExpressive) 999.dp else 12.dp))
            .then(
                if (spec.isExpressive) Modifier.background(colors.surfaceElevated.copy(alpha = 0.72f))
                else Modifier
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        NivraIcon(kind = icon, tint = tint, size = 20.dp)
    }
}
