package app.ember.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.ui.icons.EmberIcon
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(
    onDismiss: () -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onTheyOweMe: () -> Unit,
    onIOweThem: () -> Unit
) {
    val colors = Ember.colors
    val spec = Ember.spec
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.chromeBackground,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .displayCutoutPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            SectionDivider(label = "ADD")
            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAddTile(
                    icon = EmberIconKind.ARROW_UP,
                    title = "Income",
                    subtitle = "Salary, gift, refund",
                    accent = colors.income,
                    onClick = { onDismiss(); onAddIncome() },
                    modifier = Modifier.weight(1f)
                )
                QuickAddTile(
                    icon = EmberIconKind.ARROW_DOWN,
                    title = "Expense",
                    subtitle = "Food, bills, travel",
                    accent = colors.expense,
                    onClick = { onDismiss(); onAddExpense() },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAddTile(
                    icon = EmberIconKind.ARROW_UP_RIGHT,
                    title = "They owe me",
                    subtitle = "Lent money or split",
                    accent = colors.owedToMe,
                    onClick = { onDismiss(); onTheyOweMe() },
                    modifier = Modifier.weight(1f)
                )
                QuickAddTile(
                    icon = EmberIconKind.ARROW_DOWN_LEFT,
                    title = "I owe them",
                    subtitle = "Borrowed to repay",
                    accent = colors.iOwe,
                    onClick = { onDismiss(); onIOweThem() },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "IOUs stay separate from your available balance.",
                fontFamily = JetBrainsMonoFont,
                fontSize = 11.sp,
                color = colors.textMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun QuickAddTile(
    icon: EmberIconKind,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = Ember.spec
    val colors = spec.colors
    val shape = RoundedCornerShape(spec.cardRadius)

    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.surface)
            .border(BorderStroke(1.dp, colors.border), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            EmberIcon(kind = icon, tint = accent, size = 22.dp)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            fontFamily = InterFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            color = colors.textPrimary
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = subtitle,
            fontFamily = InterFont,
            fontSize = 12.sp,
            color = colors.textSecondary
        )
    }
}
