package app.nivra.ui.transactions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.core.date.DateUtils
import app.nivra.domain.model.RecurringRule
import app.nivra.domain.model.TransactionType
import app.nivra.ui.components.AmountText
import app.nivra.ui.components.EmptyState
import app.nivra.ui.components.NivraCard
import app.nivra.ui.components.NivraStatusBadge
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecurringRulesSheet(
    rules: List<RecurringRule>,
    onToggleActive: (RecurringRule) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = Nivra.colors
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "Recurring schedule",
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Auto-posted when due when you open Nivra.",
                fontSize = 12.sp,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(16.dp))

            if (rules.isEmpty()) {
                EmptyState(
                    icon = NivraIconKind.REPEAT,
                    title = "No recurring rules yet",
                    subtitle = "Choose Weekly, Monthly, or Yearly when adding a transaction to automate it."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rules.forEach { rule ->
                        val isIncome = rule.type == TransactionType.INCOME
                        NivraCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = rule.category.label,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = colors.textPrimary
                                        )
                                        NivraStatusBadge(label = rule.frequency.label, color = colors.secondary)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    AmountText(
                                        amountPaise = if (isIncome) rule.amountPaise else -rule.amountPaise,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isIncome) colors.income else colors.expense,
                                        includePlus = isIncome,
                                        spacedSign = true
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "Next: ${DateUtils.formatShortDate(rule.nextDueEpochDay)}" +
                                            if (rule.note.isNotBlank()) " · ${rule.note}" else "",
                                        fontFamily = JetBrainsMonoFont,
                                        fontSize = 10.sp,
                                        color = colors.textMuted
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Switch(
                                        checked = rule.active,
                                        onCheckedChange = { onToggleActive(rule) }
                                    )
                                    TextButton(onClick = { onDelete(rule.id) }) {
                                        Text("Remove", color = colors.expense, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
