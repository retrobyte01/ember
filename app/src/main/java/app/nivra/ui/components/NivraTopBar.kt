package app.nivra.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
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
import app.nivra.ui.theme.liquidGlassRimBrush

@Composable
fun NivraTopBar(
    modifier: Modifier = Modifier,
    titleContent: @Composable () -> Unit = { NivraWordmark() },
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = Nivra.colors
    val spec = Nivra.spec

    val barBg = when {
        spec.useGlassBackdrop && spec.isLightAppearance -> Color.White.copy(alpha = 0.62f)
        spec.useGlassBackdrop -> Color(0xFF13151C).copy(alpha = 0.56f)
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
                .height(if (spec.isExpressive || spec.useGlassBackdrop) 66.dp else 60.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(contentAlignment = Alignment.CenterStart) {
                titleContent()
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (spec.isExpressive || spec.useGlassBackdrop) 8.dp else 4.dp),
                content = actions
            )
        }
        if (!spec.isExpressive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (spec.useGlassBackdrop) 0.5.dp else 1.dp)
                    .background(
                        if (spec.useGlassBackdrop) colors.textPrimary.copy(alpha = 0.08f)
                        else colors.border
                    )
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
    val shape = if (spec.useGlassBackdrop || spec.isExpressive) CircleShape else RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(shape)
            .then(
                when {
                    spec.useGlassBackdrop -> Modifier
                        .background(
                            if (spec.isLightAppearance) Color.White.copy(alpha = 0.64f)
                            else Color.White.copy(alpha = 0.14f)
                        )
                        .border(BorderStroke(0.8.dp, liquidGlassRimBrush(spec.isLightAppearance)), shape)
                    spec.isExpressive -> Modifier.background(colors.surfaceElevated.copy(alpha = 0.72f))
                    else -> Modifier
                }
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        NivraIcon(kind = icon, tint = tint, size = 19.dp)
    }
}
