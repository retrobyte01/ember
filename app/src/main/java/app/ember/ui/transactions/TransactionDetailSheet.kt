package app.ember.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.core.date.DateUtils
import app.ember.domain.model.Transaction
import app.ember.domain.model.TransactionType
import app.ember.ui.components.AmountText
import app.ember.ui.components.EmberCard
import app.ember.ui.components.EmberPrimaryButton
import app.ember.ui.components.EmberSecondaryButton
import app.ember.ui.components.EmberStatusBadge
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.icons.categoryAccentColor
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    transaction: Transaction,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDuplicateToday: () -> Unit = {},
    onDelete: () -> Unit
) {
    val colors = Ember.colors
    val spec = Ember.spec
    val isIncome = transaction.type == TransactionType.INCOME
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmDelete by remember { mutableStateOf(false) }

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
                .padding(bottom = 26.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EmberStatusBadge(
                    label = if (isIncome) "INCOME" else "EXPENSE",
                    color = if (isIncome) colors.income else colors.expense
                )
                EmberStatusBadge(
                    label = transaction.category.label,
                    color = categoryAccentColor(transaction.category)
                )
            }
            Spacer(Modifier.height(14.dp))
            AmountText(
                amountPaise = if (isIncome) transaction.amountPaise else -transaction.amountPaise,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = if (isIncome) colors.income else colors.expense,
                includePlus = isIncome,
                spacedSign = true
            )
            Spacer(Modifier.height(16.dp))

            EmberCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailLine("DATE & TIME", DateUtils.formatFullDateTime(transaction.timestampMillis))
                    DetailLine("CATEGORY", transaction.category.label)
                    DetailLine("NOTE", transaction.note.ifBlank { "No note added" })
                }
            }

            Spacer(Modifier.height(20.dp))
            EmberSecondaryButton(
                text = "Log Again Today",
                icon = EmberIconKind.REPEAT,
                tint = colors.secondary,
                outlined = true,
                onClick = onDuplicateToday,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EmberSecondaryButton(
                    text = "Delete",
                    icon = EmberIconKind.TRASH,
                    tint = colors.expense,
                    outlined = true,
                    onClick = { confirmDelete = true },
                    modifier = Modifier.weight(1f)
                )
                EmberPrimaryButton(
                    text = "Edit",
                    icon = EmberIconKind.EDIT,
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Delete transaction?", color = colors.textPrimary) },
            text = { Text("This will update your available balance immediately.", color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) {
                    Text("Delete", color = colors.expense)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel", color = colors.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    val colors = Ember.colors
    Column {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFont,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = colors.textMuted
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = InterFont,
            fontSize = 14.sp,
            color = colors.textPrimary
        )
    }
}
