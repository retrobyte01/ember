package app.ember.ui.analytics

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.core.money.MoneyFormatter
import app.ember.domain.model.CategoryId
import app.ember.ui.components.EmberCard
import app.ember.ui.components.EmberTextField
import app.ember.ui.icons.categoryAccentColor
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryBudgetsSheet(
    budgets: Map<CategoryId, Long>,
    spentByCategory: Map<CategoryId, Long>,
    onSetBudget: (category: CategoryId, input: String, onError: (String) -> Unit, onSuccess: () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = Ember.colors
    val currency = Ember.currency
    val hidden = Ember.hideBalances
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var editingCategory by remember { mutableStateOf<CategoryId?>(null) }
    var limitInput by remember { mutableStateOf("") }
    var limitError by remember { mutableStateOf<String?>(null) }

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
            Text(
                text = "Category budgets",
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tap any category to set a monthly spending cap.",
                fontFamily = InterFont,
                fontSize = 12.sp,
                color = colors.textSecondary
            )
            Spacer(Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CategoryId.expenseCategories.forEach { cat ->
                    val limit = budgets[cat] ?: 0L
                    val spent = spentByCategory[cat] ?: 0L
                    val accent = categoryAccentColor(cat)

                    EmberCard(
                        onClick = {
                            editingCategory = cat
                            limitInput = if (limit > 0L) MoneyFormatter.toEditableAmount(limit) else ""
                            limitError = null
                        },
                        contentPadding = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(accent)
                                )
                                Column {
                                    Text(
                                        text = cat.label,
                                        fontFamily = InterFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = if (hidden) "Spent ${currency.symbol} ••••" else "Spent ${MoneyFormatter.format(spent, currency)}",
                                        fontFamily = JetBrainsMonoFont,
                                        fontSize = 10.sp,
                                        color = colors.textMuted
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    limit <= 0L -> "Set cap"
                                    hidden -> "${currency.symbol} ••••"
                                    else -> MoneyFormatter.format(limit, currency)
                                },
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = when {
                                    limit <= 0L -> colors.textMuted
                                    spent > limit -> colors.expense
                                    else -> colors.primary
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val targetCat = editingCategory
    if (targetCat != null) {
        AlertDialog(
            onDismissRequest = { editingCategory = null },
            containerColor = colors.surfaceElevated,
            title = { Text("${targetCat.label} limit", color = colors.textPrimary) },
            text = {
                Column(modifier = Modifier.imePadding(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EmberTextField(
                        value = limitInput,
                        onValueChange = {
                            limitInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }
                            limitError = null
                        },
                        label = "Monthly cap (0 or blank to clear)",
                        placeholder = "5,000",
                        prefix = currency.symbol,
                        error = limitError,
                        keyboardType = KeyboardType.Decimal
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSetBudget(
                            targetCat,
                            limitInput,
                            { err -> limitError = err },
                            { editingCategory = null }
                        )
                    }
                ) { Text("Save", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}
