package app.nivra.ui.people

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.core.date.DateUtils
import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.IouWithDetails
import app.nivra.domain.model.Person
import app.nivra.ui.components.NivraChip
import app.nivra.ui.components.NivraPrimaryButton
import app.nivra.ui.components.NivraSecondaryButton
import app.nivra.ui.components.NivraTextField
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddIouSheet(
    initialDirection: IouDirection,
    knownPeople: List<Person>,
    existing: IouWithDetails? = null,
    onDismiss: () -> Unit,
    onSave: (
        existingIou: IouWithDetails?,
        personName: String,
        direction: IouDirection,
        amountInput: String,
        reason: String,
        createdEpochDay: Long,
        dueEpochDay: Long?,
        note: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) -> Unit
) {
    val colors = Nivra.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var personName by remember(existing) { mutableStateOf(existing?.person?.name ?: "") }
    var direction by remember(existing, initialDirection) {
        mutableStateOf(existing?.iou?.direction ?: initialDirection)
    }
    var amountInput by remember(existing) {
        mutableStateOf(existing?.let { MoneyFormatter.toEditableAmount(it.iou.originalAmountPaise) } ?: "")
    }
    var reason by remember(existing) { mutableStateOf(existing?.iou?.reason ?: "") }
    var createdEpochDay by remember(existing) {
        mutableLongStateOf(existing?.iou?.createdEpochDay ?: DateUtils.todayEpochDay())
    }
    var dueEpochDay by remember(existing) { mutableStateOf(existing?.iou?.dueEpochDay) }
    var note by remember(existing) { mutableStateOf(existing?.iou?.note ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    var pickingDue by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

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
                text = if (existing != null) "Edit IOU" else "New IOU",
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(14.dp))

            NivraTextField(
                value = personName,
                onValueChange = { if (it.length <= 60) { personName = it; error = null } },
                label = "Who?",
                placeholder = "Rahul, Aarav, Priya..."
            )

            if (knownPeople.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    knownPeople.take(10).forEach { p ->
                        NivraChip(
                            label = p.name,
                            selected = personName.trim().equals(p.name, ignoreCase = true),
                            onClick = { personName = p.name; error = null }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NivraChip(
                    label = "They owe me",
                    selected = direction == IouDirection.THEY_OWE_ME,
                    accentColor = colors.owedToMe,
                    onClick = { direction = IouDirection.THEY_OWE_ME },
                    modifier = Modifier.weight(1f)
                )
                NivraChip(
                    label = "I owe them",
                    selected = direction == IouDirection.I_OWE_THEM,
                    accentColor = colors.iOwe,
                    onClick = { direction = IouDirection.I_OWE_THEM },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))
            NivraTextField(
                value = amountInput,
                onValueChange = {
                    amountInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' || ch == '+' || ch == '-' }
                    error = null
                },
                label = "Amount",
                placeholder = "1,500",
                prefix = Nivra.currency.symbol,
                keyboardType = KeyboardType.Text,
                largeAmountStyle = true
            )

            Spacer(Modifier.height(14.dp))
            NivraTextField(
                value = reason,
                onValueChange = { if (it.length <= 100) { reason = it; error = null } },
                label = "Reason",
                placeholder = "Concert tickets, dinner split..."
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NivraSecondaryButton(
                    text = "Date: ${DateUtils.formatShortDate(createdEpochDay)}",
                    icon = NivraIconKind.CALENDAR,
                    tint = colors.textPrimary,
                    outlined = true,
                    onClick = { pickingDue = false; showDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
                NivraSecondaryButton(
                    text = dueEpochDay?.let { "Due: ${DateUtils.formatShortDate(it)}" } ?: "Set due date",
                    icon = NivraIconKind.CLOCK,
                    tint = if (dueEpochDay != null) colors.secondary else colors.textSecondary,
                    outlined = true,
                    onClick = { pickingDue = true; showDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))
            NivraTextField(
                value = note,
                onValueChange = { if (it.length <= 150) note = it },
                label = "Note (optional)",
                placeholder = "Any extra details..."
            )

            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = error!!,
                    fontFamily = InterFont,
                    fontSize = 13.sp,
                    color = colors.expense
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Does not change your available balance automatically.",
                fontFamily = JetBrainsMonoFont,
                fontSize = 10.sp,
                color = colors.textMuted
            )

            Spacer(Modifier.height(16.dp))
            NivraPrimaryButton(
                text = if (existing != null) "SAVE CHANGES" else "SAVE IOU",
                containerColor = if (direction == IouDirection.THEY_OWE_ME) colors.owedToMe else colors.iOwe,
                onClick = {
                    onSave(
                        existing,
                        personName,
                        direction,
                        amountInput,
                        reason,
                        createdEpochDay,
                        dueEpochDay,
                        note,
                        { msg -> error = msg },
                        onDismiss
                    )
                }
            )
        }
    }

    if (showDatePicker) {
        val currentDay = if (pickingDue) dueEpochDay ?: createdEpochDay else createdEpochDay
        val initialUtcMillis = LocalDate.ofEpochDay(currentDay)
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
                            val picked = Instant.ofEpochMilli(utc).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                            if (pickingDue) dueEpochDay = picked else createdEpochDay = picked
                            error = null
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                Row {
                    if (pickingDue && dueEpochDay != null) {
                        TextButton(onClick = { dueEpochDay = null; showDatePicker = false }) {
                            Text("Clear")
                        }
                    }
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
