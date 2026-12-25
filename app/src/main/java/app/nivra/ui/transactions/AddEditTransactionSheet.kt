package app.nivra.ui.transactions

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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.core.date.DateUtils
import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.CategoryId
import app.nivra.domain.model.RecurringFrequency
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import app.nivra.ui.components.NivraChip
import app.nivra.ui.components.NivraPrimaryButton
import app.nivra.ui.components.NivraSecondaryButton
import app.nivra.ui.components.NivraTextField
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.icons.categoryAccentColor
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    initialType: TransactionType,
    existing: Transaction? = null,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        type: TransactionType,
        amountInput: String,
        category: CategoryId,
        timestampMillis: Long,
        note: String,
        recurringFrequency: RecurringFrequency?,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) -> Unit
) {
    val colors = Nivra.colors
    val currency = Nivra.currency
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var type by remember(existing, initialType) { mutableStateOf(existing?.type ?: initialType) }
    var amountInput by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormatter.toEditableAmount(it.amountPaise) } ?: "")
    }
    var category by remember(existing, type) {
        val allowed = CategoryId.forType(type)
        mutableStateOf(
            if (existing != null && existing.category in allowed) existing.category
            else allowed.first()
        )
    }
    var timestampMillis by remember(existing) {
        mutableLongStateOf(existing?.timestampMillis ?: System.currentTimeMillis())
    }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var recurring by remember { mutableStateOf<RecurringFrequency?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val availableCategories = CategoryId.forType(type)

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
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Text(
                text = if (existing != null) "Edit transaction" else if (type == TransactionType.INCOME) "Add income" else "Add expense",
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NivraChip(
                    label = "Expense",
                    selected = type == TransactionType.EXPENSE,
                    accentColor = colors.expense,
                    onClick = {
                        type = TransactionType.EXPENSE
                        if (category !in CategoryId.expenseCategories) category = CategoryId.FOOD
                    },
                    modifier = Modifier.weight(1f)
                )
                NivraChip(
                    label = "Income",
                    selected = type == TransactionType.INCOME,
                    accentColor = colors.income,
                    onClick = {
                        type = TransactionType.INCOME
                        if (category !in CategoryId.incomeCategories) category = CategoryId.POCKET_MONEY
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))

            NivraTextField(
                value = amountInput,
                onValueChange = {
                    amountInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' || ch == '+' || ch == '-' }
                    amountError = null
                },
                label = "Amount (supports + / − math)",
                placeholder = "350 or 120+80",
                prefix = currency.symbol,
                error = amountError,
                keyboardType = KeyboardType.Text,
                largeAmountStyle = true
            )

            val exprPreview = if (MoneyFormatter.hasArithmeticOperator(amountInput)) {
                MoneyFormatter.parseExpressionToMinorUnits(amountInput)
            } else null
            if (exprPreview != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "= ${MoneyFormatter.format(exprPreview, currency)}",
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.primary
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50L, 100L, 500L).forEach { addUnits ->
                    NivraChip(
                        label = "+${currency.symbol}$addUnits",
                        selected = false,
                        onClick = {
                            val current = MoneyFormatter.parseExpressionToMinorUnits(amountInput) ?: 0L
                            amountInput = MoneyFormatter.toEditableAmount(current + addUnits * 100L)
                            amountError = null
                        }
                    )
                }
                NivraChip(
                    label = "+",
                    selected = false,
                    accentColor = colors.secondary,
                    onClick = {
                        if (amountInput.isNotBlank() && !amountInput.endsWith("+") && !amountInput.endsWith("-")) {
                            amountInput += "+"
                        }
                    }
                )
                NivraChip(
                    label = "−",
                    selected = false,
                    accentColor = colors.secondary,
                    onClick = {
                        if (amountInput.isNotBlank() && !amountInput.endsWith("+") && !amountInput.endsWith("-")) {
                            amountInput += "-"
                        }
                    }
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "CATEGORY",
                fontFamily = JetBrainsMonoFont,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                color = colors.textMuted
            )
            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableCategories.forEach { cat ->
                    NivraChip(
                        label = cat.label,
                        selected = category == cat,
                        accentColor = categoryAccentColor(cat),
                        leadingDotColor = categoryAccentColor(cat),
                        onClick = { category = cat }
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            val epochDay = DateUtils.millisToLocalDate(timestampMillis).toEpochDay()
            NivraSecondaryButton(
                text = DateUtils.formatShortDate(epochDay),
                icon = NivraIconKind.CALENDAR,
                tint = colors.textPrimary,
                outlined = true,
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth()
            )

            if (existing == null) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "REPEAT",
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    color = colors.textMuted
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NivraChip(
                        label = "One-time",
                        selected = recurring == null,
                        onClick = { recurring = null }
                    )
                    RecurringFrequency.entries.forEach { freq ->
                        NivraChip(
                            label = freq.label,
                            selected = recurring == freq,
                            accentColor = colors.secondary,
                            onClick = { recurring = freq }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            NivraTextField(
                value = note,
                onValueChange = { if (it.length <= 120) note = it },
                label = "Note (optional)",
                placeholder = "Lunch with friends, metro pass..."
            )

            Spacer(Modifier.height(22.dp))
            NivraPrimaryButton(
                text = if (existing != null) "SAVE CHANGES" else if (type == TransactionType.INCOME) "SAVE INCOME" else "SAVE EXPENSE",
                containerColor = if (type == TransactionType.INCOME) colors.income else colors.primary,
                onClick = {
                    onSave(
                        existing?.id ?: 0L,
                        type,
                        amountInput,
                        category,
                        timestampMillis,
                        note,
                        if (existing == null) recurring else null,
                        { err -> amountError = err },
                        onDismiss
                    )
                }
            )
        }
    }

    if (showDatePicker) {
        val initialUtcMillis = DateUtils.millisToLocalDate(timestampMillis)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { utc ->
                            val picked = Instant.ofEpochMilli(utc).atZone(ZoneOffset.UTC).toLocalDate()
                            // Preserve existing time-of-day when editing
                            val zone = ZoneId.systemDefault()
                            val existingTime = Instant.ofEpochMilli(timestampMillis).atZone(zone).toLocalTime()
                            timestampMillis = picked.atTime(existingTime).atZone(zone).toInstant().toEpochMilli()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
