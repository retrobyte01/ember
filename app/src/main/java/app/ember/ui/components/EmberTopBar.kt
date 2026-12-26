package app.ember.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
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
import app.ember.ui.icons.EmberIcon
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.icons.EmberWordmark
import app.ember.ui.theme.Ember

@Composable
fun EmberTopBar(
    modifier: Modifier = Modifier,
    titleContent: @Composable () -> Unit = { EmberWordmark() },
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = Ember.colors
    val spec = Ember.spec

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (spec.isExpressive) colors.background else colors.chromeBackground)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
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
                    .background(colors.border)
            )
        }
    }
}

@Composable
fun TopBarIconAction(
    icon: EmberIconKind,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = Ember.colors.textPrimary
) {
    val spec = Ember.spec
    val colors = spec.colors
    val shape = if (spec.isExpressive) CircleShape else RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(shape)
            .then(
                if (spec.isExpressive) Modifier.background(colors.surfaceElevated.copy(alpha = 0.72f))
                else Modifier
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        EmberIcon(kind = icon, tint = tint, size = 19.dp)
    }
}
