package app.nivra.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.liquidGlassRimBrush
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.roundToInt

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
    val hazeState = Nivra.hazeState

    if (spec.useFloatingGlassBar) {
        val isLight = spec.isLightAppearance
        val capsule = RoundedCornerShape(999.dp)
        val selectedIndex = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
        val animatedIndex by animateFloatAsState(
            targetValue = selectedIndex.toFloat(),
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = 360f
            ),
            label = "glassTabSlide"
        )

        val shellTint = if (isLight) Color(0xFFFAFAFC).copy(alpha = 0.56f) else Color(0xFF1A1B22).copy(alpha = 0.58f)

        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = capsule,
                        ambientColor = if (isLight) Color(0x28101A2C) else Color(0x99000000),
                        spotColor = if (isLight) Color(0x30101A2C) else Color(0xAA000000),
                        clip = false
                    )
                    .clip(capsule)
                    .then(
                        if (hazeState != null) {
                            Modifier.hazeEffect(
                                state = hazeState,
                                style = HazeStyle(
                                    backgroundColor = colors.background,
                                    tint = HazeTint(shellTint),
                                    blurRadius = 28.dp,
                                    noiseFactor = 0.04f
                                )
                            )
                        } else {
                            Modifier.background(shellTint)
                        }
                    )
                    .background(
                        Brush.verticalGradient(
                            if (isLight) listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
                            else listOf(Color.White.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.06f))
                        )
                    )
                    .border(
                        BorderStroke(1.dp, liquidGlassRimBrush(isLight = isLight, strong = true)),
                        capsule
                    )
                    .padding(4.dp)
            ) {
                val tabWidthPx = constraints.maxWidth.toFloat() / items.size.coerceAtLeast(1)

                // Continuous sliding inner Liquid Glass lens capsule (echoing iOS 26 / Kyant0)
                Box(
                    modifier = Modifier
                        .offset { IntOffset((animatedIndex * tabWidthPx).roundToInt(), 0) }
                        .width(maxWidth / items.size.coerceAtLeast(1))
                        .fillMaxHeight()
                        .clip(capsule)
                        .background(
                            if (isLight) {
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.62f))
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.10f))
                                )
                            }
                        )
                        .border(
                            BorderStroke(
                                0.8.dp,
                                liquidGlassRimBrush(isLight = isLight, strong = true)
                            ),
                            capsule
                        )
                )

                Row(
                    modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        GlassNavTab(
                            item = item,
                            selected = item.route == selectedRoute,
                            onClick = { onSelect(item.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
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
private fun GlassNavTab(
    item: NavBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Nivra.colors
    val tint by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.textPrimary.copy(alpha = 0.72f),
        animationSpec = tween(180),
        label = "glassTabTint"
    )
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        NivraIcon(kind = item.icon, tint = tint, size = 20.dp)
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.label,
            fontFamily = InterFont,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 10.sp,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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
