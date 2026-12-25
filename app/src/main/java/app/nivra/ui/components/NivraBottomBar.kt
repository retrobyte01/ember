package app.nivra.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.Nivra

data class NavBarItem(
    val route: String,
    val label: String,
    val icon: NivraIconKind
)

@Composable
fun NivraBottomBar(
    items: List<NavBarItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = Nivra.spec
    val colors = spec.colors

    if (spec.useFloatingGlassBar) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val capsule = RoundedCornerShape(999.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(capsule)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xCC1E2942),
                                Color(0xCC10182C)
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.38f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            )
                        ),
                        capsule
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    NavTab(
                        item = item,
                        selected = item.route == selectedRoute,
                        onClick = { onSelect(item.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(colors.chromeBackground)
                .navigationBarsPadding()
        ) {
            if (!spec.isExpressive) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.border)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = if (spec.isExpressive) 10.dp else 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    NavTab(
                        item = item,
                        selected = item.route == selectedRoute,
                        onClick = { onSelect(item.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NavTab(
    item: NavBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = Nivra.spec
    val colors = spec.colors
    val iconTint by animateColorAsState(
        targetValue = when {
            selected && spec.isExpressive -> colors.onSecondaryContainer
            selected -> colors.primary
            else -> colors.textSecondary
        },
        animationSpec = tween(180),
        label = "navIcon"
    )
    val labelTint by animateColorAsState(
        targetValue = if (selected) colors.textPrimary else colors.textMuted,
        animationSpec = tween(180),
        label = "navLabel"
    )
    val pillBg by animateColorAsState(
        targetValue = when {
            selected && spec.isExpressive -> colors.secondaryContainer
            selected -> colors.primaryContainer
            else -> Color.Transparent
        },
        animationSpec = tween(180),
        label = "navPill"
    )
    val pillWidth by animateDpAsState(
        targetValue = if (selected) (if (spec.isExpressive) 60.dp else 52.dp) else 32.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pillW"
    )

    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(pillWidth)
                .height(if (spec.isExpressive) 32.dp else 30.dp)
                .clip(RoundedCornerShape(spec.navPillRadius))
                .background(pillBg),
            contentAlignment = Alignment.Center
        ) {
            NivraIcon(
                kind = item.icon,
                tint = iconTint,
                size = 20.dp
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = item.label,
            fontFamily = InterFont,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            color = labelTint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
