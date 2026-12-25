package app.ember.ui.transactions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.core.date.DateUtils
import app.ember.domain.model.CategoryId
import app.ember.domain.model.RecurringFrequency
import app.ember.domain.model.RecurringRule
import app.ember.domain.model.TransactionType
import app.ember.ui.components.AmountText
import app.ember.ui.components.EmptyState
import app.ember.ui.components.EmberCard
import app.ember.ui.components.EmberChip
import app.ember.ui.components.EmberPrimaryButton
import app.ember.ui.components.EmberSecondaryButton
import app.ember.ui.components.EmberStatusBadge
import app.ember.ui.components.EmberTextField
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.icons.categoryAccentColor
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecurringRulesSheet(
    rules: List<RecurringRule>,
    onAddRule: (
        type: TransactionType,
        amountInput: String,
        category: CategoryId,
        frequency: RecurringFrequency,
        startEpochDay: Long,
        note: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, ok -> ok() },
    onRunDueNow: () -> Unit = {},
    onToggleActive: (RecurringRule) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = Ember.colors
    val currency = Ember.currency
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showCreateForm by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amountInput by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CategoryId.BILLS) }
    var frequency by remember { mutableStateOf(RecurringFrequency.MONTHLY) }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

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
                .imePadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Recurring schedule",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Auto-posted when due when you open Ember.",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                }
                if (rules.isNotEmpty()) {
                    TextButton(onClick = onRunDueNow) {
                        Text("Check due", color = colors.secondary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            EmberSecondaryButton(
                text = if (showCreateForm) "Close new rule" else "Create recurring rule",
                icon = if (showCreateForm) EmberIconKind.CLOSE else EmberIconKind.PLUS,
                tint = colors.primary,
                outlined = true,
                onClick = { showCreateForm = !showCreateForm; error = null },
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = showCreateForm) {
                EmberCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    elevated = true,
                    contentPadding = 14.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EmberChip(
                                label = "Expense",
                                selected = type == TransactionType.EXPENSE,
                                accentColor = colors.expense,
                                onClick = {
                                    type = TransactionType.EXPENSE
                                    if (category !in CategoryId.expenseCategories) category = CategoryId.BILLS
                                },
                                modifier = Modifier.weight(1f)
                            )
                            EmberChip(
                                label = "Income",
                                selected = type == TransactionType.INCOME,
                                accentColor = colors.income,
                                onClick = {
                                    type = TransactionType.INCOME
                                    if (category !in CategoryId.incomeCategories) category = CategoryId.SALARY
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        EmberTextField(
                            value = amountInput,
                            onValueChange = {
                                amountInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }
                                error = null
                            },
                            label = "Amount",
                            placeholder = "1,200",
                            prefix = currency.symbol,
                            error = error,
                            keyboardType = KeyboardType.Decimal
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CategoryId.forType(type).forEach { cat ->
                                EmberChip(
                                    label = cat.label,
                                    selected = category == cat,
                                    accentColor = categoryAccentColor(cat),
                                    onClick = { category = cat }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RecurringFrequency.entries.forEach { f ->
                                EmberChip(
                                    label = f.label,
                                    selected = frequency == f,
                                    accentColor = colors.secondary,
                                    onClick = { frequency = f }
                                )
                            }
                        }
                        EmberTextField(
                            value = note,
                            onValueChange = { if (it.length <= 120) note = it },
                            label = "Note (optional)",
                            placeholder = "Rent, broadband, SIP..."
                        )
                        EmberPrimaryButton(
                            text = "ADD SCHEDULE",
                            containerColor = colors.primary,
                            onClick = {
                                onAddRule(
                                    type,
                                    amountInput,
                                    category,
                                    frequency,
                                    DateUtils.todayEpochDay(),
                                    note,
                                    { err -> error = err },
                                    {
                                        amountInput = ""
                                        note = ""
                                        error = null
                                        showCreateForm = false
                                    }
                                )
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (rules.isEmpty() && !showCreateForm) {
                EmptyState(
                    icon = EmberIconKind.REPEAT,
                    title = "No recurring rules yet",
                    subtitle = "Automate rent, subscriptions, pocket money, or salary right here."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rules.forEach { rule ->
                        val isIncome = rule.type == TransactionType.INCOME
                        EmberCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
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
                                        EmberStatusBadge(label = rule.frequency.label, color = colors.secondary)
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
