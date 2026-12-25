package app.nivra.ui.people

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.core.date.DateUtils
import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.IouStatus
import app.nivra.domain.model.IouWithDetails
import app.nivra.ui.components.AmountText
import app.nivra.ui.components.NivraCard
import app.nivra.ui.components.NivraChip
import app.nivra.ui.components.NivraPrimaryButton
import app.nivra.ui.components.NivraSecondaryButton
import app.nivra.ui.components.NivraStatusBadge
import app.nivra.ui.components.NivraTextField
import app.nivra.ui.components.SectionDivider
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IouDetailSheet(
    item: IouWithDetails,
    onDismiss: () -> Unit,
    onRecordPayment: (
        amountInput: String,
        note: String,
        alsoRecordTransaction: Boolean,
        onError: (String) -> Unit,
        onSuccess: () -> Unit
    ) -> Unit,
    onShareQr: (QrShareMode) -> Unit = {},
    onEditIou: () -> Unit = {},
    onSuppressAutoLock: () -> Unit = {},
    onDeletePayment: (Long) -> Unit,
    onDeleteIou: () -> Unit
) {
    val context = LocalContext.current
    val colors = Nivra.colors
    val currency = Nivra.currency
    val spec = Nivra.spec
    val directionAccent = if (item.iou.direction == IouDirection.THEY_OWE_ME) colors.owedToMe else colors.iOwe
    val statusColor = iouStatusColor(item.status)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showPaymentForm by remember { mutableStateOf(false) }
    var paymentInput by remember { mutableStateOf("") }
    var paymentNote by remember { mutableStateOf("") }
    var alsoUpdateBalance by remember { mutableStateOf(false) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = item.progressFraction,
        animationSpec = tween(420),
        label = "detailProgress"
    )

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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NivraStatusBadge(
                    label = if (item.iou.direction == IouDirection.THEY_OWE_ME) "THEY OWE YOU" else "YOU OWE",
                    color = directionAccent
                )
                NivraStatusBadge(label = item.status.label, color = statusColor)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = item.person.name,
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = colors.textPrimary
            )
            Text(
                text = item.iou.reason,
                fontFamily = InterFont,
                fontSize = 15.sp,
                color = colors.textSecondary
            )

            Spacer(Modifier.height(16.dp))
            NivraCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatCell("ORIGINAL", item.iou.originalAmountPaise, colors.textPrimary)
                        StatCell("PAID", item.paidPaise, colors.income)
                        StatCell("REMAINING", item.remainingPaise, if (item.remainingPaise == 0L) colors.income else directionAccent)
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(colors.surfaceElevated)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (item.status == IouStatus.PAID) colors.income else directionAccent)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Created ${DateUtils.formatShortDate(item.iou.createdEpochDay)}",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 10.sp,
                            color = colors.textMuted
                        )
                        Text(
                            text = item.iou.dueEpochDay?.let { "Due ${DateUtils.formatShortDate(it)}" } ?: "No due date",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 10.sp,
                            color = if (item.status == IouStatus.OVERDUE) colors.expense else colors.textMuted
                        )
                    }
                    if (item.iou.note.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = item.iou.note,
                            fontFamily = InterFont,
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            if (item.remainingPaise > 0L) {
                Spacer(Modifier.height(16.dp))
                if (!showPaymentForm) {
                    NivraPrimaryButton(
                        text = "RECORD PAYMENT",
                        containerColor = directionAccent,
                        onClick = { showPaymentForm = true }
                    )
                }

                AnimatedVisibility(visible = showPaymentForm) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NivraTextField(
                            value = paymentInput,
                            onValueChange = {
                                paymentInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }
                                paymentError = null
                            },
                            label = "Payment amount",
                            placeholder = MoneyFormatter.toEditableAmount(item.remainingPaise),
                            prefix = Nivra.currency.symbol,
                            error = paymentError,
                            keyboardType = KeyboardType.Decimal,
                            largeAmountStyle = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val half = item.remainingPaise / 2L
                            if (half > 0L) {
                                NivraChip(
                                    label = "Half (${MoneyFormatter.format(half, Nivra.currency)})",
                                    selected = false,
                                    onClick = {
                                        paymentInput = MoneyFormatter.toEditableAmount(half)
                                        paymentError = null
                                    }
                                )
                            }
                            NivraChip(
                                label = "Full (${MoneyFormatter.format(item.remainingPaise, Nivra.currency)})",
                                selected = false,
                                accentColor = colors.income,
                                onClick = {
                                    paymentInput = MoneyFormatter.toEditableAmount(item.remainingPaise)
                                    paymentError = null
                                }
                            )
                        }
                        NivraTextField(
                            value = paymentNote,
                            onValueChange = { if (it.length <= 100) paymentNote = it },
                            label = "Note (optional)",
                            placeholder = "UPI, cash..."
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = alsoUpdateBalance,
                                onCheckedChange = { alsoUpdateBalance = it }
                            )
                            Text(
                                text = if (item.iou.direction == IouDirection.THEY_OWE_ME) {
                                    "Also add to available balance as income"
                                } else {
                                    "Also deduct from available balance as expense"
                                },
                                fontFamily = InterFont,
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NivraSecondaryButton(
                                text = "Cancel",
                                tint = colors.textSecondary,
                                outlined = true,
                                onClick = { showPaymentForm = false; paymentError = null },
                                modifier = Modifier.weight(1f)
                            )
                            NivraPrimaryButton(
                                text = "SAVE",
                                containerColor = colors.income,
                                onClick = {
                                    onRecordPayment(
                                        paymentInput,
                                        paymentNote,
                                        alsoUpdateBalance,
                                        { err -> paymentError = err },
                                        {
                                            paymentInput = ""
                                            paymentNote = ""
                                            paymentError = null
                                            alsoUpdateBalance = false
                                            showPaymentForm = false
                                        }
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NivraSecondaryButton(
                    text = "Share QR",
                    icon = NivraIconKind.QR,
                    tint = colors.secondary,
                    outlined = true,
                    onClick = { onShareQr(QrShareMode.NEW_IOU) },
                    modifier = Modifier.weight(1f)
                )
                if (item.remainingPaise > 0L) {
                    NivraSecondaryButton(
                        text = "Settle QR",
                        icon = NivraIconKind.CHECK,
                        tint = colors.income,
                        outlined = true,
                        onClick = { onShareQr(QrShareMode.SETTLEMENT) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NivraSecondaryButton(
                    text = "Edit IOU",
                    icon = NivraIconKind.EDIT,
                    tint = colors.primary,
                    outlined = true,
                    onClick = onEditIou,
                    modifier = Modifier.weight(1f)
                )
                NivraSecondaryButton(
                    text = "Share summary",
                    icon = NivraIconKind.INFO,
                    tint = colors.textPrimary,
                    outlined = true,
                    onClick = {
                        val amtText = MoneyFormatter.format(item.remainingPaise, currency)
                        val dirText = if (item.iou.direction == IouDirection.THEY_OWE_ME) {
                            "${item.person.name} owes $amtText"
                        } else {
                            "Owe ${item.person.name} $amtText"
                        }
                        val dueText = item.iou.dueEpochDay?.let { "\nDue: ${DateUtils.formatShortDate(it)}" } ?: ""
                        val summary = "$dirText\nReason: ${item.iou.reason}$dueText"
                        onSuppressAutoLock()
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, "Share IOU summary"))
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionDivider(label = "PAYMENT HISTORY")
            Spacer(Modifier.height(12.dp))

            if (item.payments.isEmpty()) {
                Text(
                    text = "No payments recorded yet.",
                    fontFamily = InterFont,
                    fontSize = 13.sp,
                    color = colors.textMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.payments.forEach { p ->
                        NivraCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    AmountText(
                                        amountPaise = p.amountPaise,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.income
                                    )
                                    val meta = buildString {
                                        append(DateUtils.formatFullDateTime(p.paidAtMillis))
                                        if (p.note.isNotBlank()) append(" · ${p.note}")
                                    }
                                    Text(
                                        text = meta,
                                        fontFamily = InterFont,
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }
                                TextButton(onClick = { onDeletePayment(p.id) }) {
                                    Text("Undo", color = colors.expense, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            NivraSecondaryButton(
                text = "Delete IOU",
                icon = NivraIconKind.TRASH,
                tint = colors.expense,
                outlined = true,
                onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Delete IOU?", color = colors.textPrimary) },
            text = { Text("This removes the IOU and its payment history permanently.", color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDeleteIou() }) {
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
private fun StatCell(label: String, amountPaise: Long, color: Color) {
    Column {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFont,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            color = Nivra.colors.textMuted
        )
        Spacer(Modifier.height(3.dp))
        AmountText(
            amountPaise = amountPaise,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}
