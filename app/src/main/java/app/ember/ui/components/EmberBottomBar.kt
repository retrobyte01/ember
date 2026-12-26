package app.ember.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.ui.icons.EmberIcon
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.Ember

data class NavBarItem(
    val route: String,
    val label: String,
    val icon: EmberIconKind
)

@Composable
fun EmberBottomBar(
    items: List<NavBarItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = Ember.spec
    val colors = spec.colors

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
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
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

@Composable
private fun NavTab(
    item: NavBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = Ember.spec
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
            EmberIcon(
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
