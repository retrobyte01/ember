package app.nivra.ui.people

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.nivra.core.date.DateUtils
import app.nivra.core.money.MoneyFormatter
import app.nivra.core.qr.IouQrCodec
import app.nivra.core.qr.QrBitmapGenerator
import app.nivra.core.qr.QrPayload
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.IouWithDetails
import app.nivra.ui.components.AmountText
import app.nivra.ui.components.NivraCard
import app.nivra.ui.components.NivraChip
import app.nivra.ui.components.NivraPrimaryButton
import app.nivra.ui.components.NivraSecondaryButton
import app.nivra.ui.components.NivraStatusBadge
import app.nivra.ui.components.NivraTextField
import app.nivra.ui.components.TopBarIconAction
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

enum class QrShareMode {
    NEW_IOU,
    SETTLEMENT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrShareSheet(
    item: IouWithDetails,
    initialMode: QrShareMode,
    savedDisplayName: String,
    onSaveDisplayName: (String) -> Unit,
    ensureRef: suspend () -> String,
    onDismiss: () -> Unit
) {
    val colors = Nivra.colors
    val currency = Nivra.currency
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var ref by remember(item.iou.id) { mutableStateOf(item.iou.externalRef) }
    var myName by remember(savedDisplayName) { mutableStateOf(savedDisplayName) }
    var settleAmountInput by remember(item.iou.id, item.remainingPaise) {
        mutableStateOf(MoneyFormatter.toEditableAmount(item.remainingPaise))
    }
    val settleNonce = remember(item.iou.id) { IouQrCodec.newNonce() }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(item.iou.id) {
        if (ref.isNullOrBlank()) {
            ref = ensureRef()
        }
    }

    val settlePaise = MoneyFormatter.parseToMinorUnits(settleAmountInput)
    val effectiveSender = myName.trim().ifEmpty { "Nivra user" }

    LaunchedEffect(ref, mode, settlePaise, effectiveSender) {
        val currentRef = ref ?: return@LaunchedEffect
        amountError = null
        val raw = when (mode) {
            QrShareMode.NEW_IOU -> IouQrCodec.encodeNewIou(
                QrPayload.NewIouRequest(
                    ref = currentRef,
                    senderDirection = item.iou.direction,
                    amountPaise = item.iou.originalAmountPaise,
                    reason = item.iou.reason,
                    createdEpochDay = item.iou.createdEpochDay,
                    dueEpochDay = item.iou.dueEpochDay,
                    senderName = effectiveSender,
                    note = item.iou.note
                )
            )
            QrShareMode.SETTLEMENT -> {
                if (settlePaise == null || settlePaise <= 0L) {
                    amountError = "Enter a valid amount"
                    qrBitmap = null
                    return@LaunchedEffect
                }
                if (settlePaise > item.remainingPaise) {
                    amountError = "Exceeds remaining ${MoneyFormatter.format(item.remainingPaise, currency)}"
                    qrBitmap = null
                    return@LaunchedEffect
                }
                IouQrCodec.encodePayment(
                    QrPayload.PaymentRequest(
                        ref = currentRef,
                        amountPaise = settlePaise,
                        nonce = settleNonce,
                        senderName = effectiveSender,
                        note = item.iou.reason
                    )
                )
            }
        }
        qrBitmap = withContext(Dispatchers.Default) {
            QrBitmapGenerator.generate(raw, sizePx = 620)
        }
    }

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
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .navigationBarsPadding()
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (mode == QrShareMode.NEW_IOU) "Share IOU QR" else "Settlement QR",
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (mode == QrShareMode.NEW_IOU) {
                    "Have ${item.person.name} scan this in Nivra to add the linked IOU."
                } else {
                    "Have ${item.person.name} scan this to deduct the payment automatically."
                },
                fontFamily = InterFont,
                fontSize = 13.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )

            if (item.remainingPaise > 0L) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NivraChip(
                        label = "Share IOU",
                        selected = mode == QrShareMode.NEW_IOU,
                        onClick = { mode = QrShareMode.NEW_IOU },
                        modifier = Modifier.weight(1f)
                    )
                    NivraChip(
                        label = "Settle / Pay",
                        selected = mode == QrShareMode.SETTLEMENT,
                        accentColor = colors.income,
                        onClick = { mode = QrShareMode.SETTLEMENT },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (mode == QrShareMode.NEW_IOU) {
                Spacer(Modifier.height(12.dp))
                NivraTextField(
                    value = myName,
                    onValueChange = {
                        if (it.length <= 40) {
                            myName = it
                            onSaveDisplayName(it)
                        }
                    },
                    label = "Your name (shown to scanner)",
                    placeholder = "Your name"
                )
            } else {
                Spacer(Modifier.height(12.dp))
                NivraTextField(
                    value = settleAmountInput,
                    onValueChange = { settleAmountInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                    label = "Amount to deduct",
                    placeholder = MoneyFormatter.toEditableAmount(item.remainingPaise),
                    prefix = currency.symbol,
                    error = amountError,
                    keyboardType = KeyboardType.Decimal
                )
            }

            Spacer(Modifier.height(18.dp))

            // High-contrast white card ensures instant scanning across any theme
            Box(
                modifier = Modifier
                    .size(236.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                val bmp = qrBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Nivra QR Code",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = amountError ?: "Generating...",
                        color = Color.DarkGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "REF: ${ref ?: "..."}",
                fontFamily = JetBrainsMonoFont,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = colors.textMuted
            )
            Spacer(Modifier.height(16.dp))
            NivraPrimaryButton(text = "DONE", onClick = onDismiss)
        }
    }
}

@Composable
fun QrScannerDialog(
    onSuppressAutoLock: () -> Unit,
    onResult: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = Nivra.colors

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            onSuppressAutoLock()
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (hasPermission) {
                CameraQrPreview(onDecoded = onResult)
                // Clean centered targeting frame
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(250.dp)
                        .border(2.5.dp, colors.primary, RoundedCornerShape(24.dp))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Point at a Nivra IOU or Settlement QR",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "100% offline camera scan — nothing leaves your device.",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Camera permission needed",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Grant camera access only to scan Nivra QR codes from another phone.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(22.dp))
                    NivraPrimaryButton(
                        text = "ALLOW CAMERA",
                        onClick = {
                            onSuppressAutoLock()
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(14.dp)
            ) {
                TopBarIconAction(
                    icon = NivraIconKind.CLOSE,
                    contentDescription = "Close scanner",
                    tint = Color.White,
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
private fun CameraQrPreview(onDecoded: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val delivered = remember { AtomicBoolean(false) }
    val executor = remember { Executors.newSingleThreadExecutor() }

    var boundProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { boundProvider?.unbindAll() }
            executor.shutdown()
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val provider = cameraProviderFuture.get()
                boundProvider = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val reader = MultiFormatReader().apply {
                    setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)))
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { imgAnalysis ->
                        imgAnalysis.setAnalyzer(executor) { proxy ->
                            try {
                                val text = decodeProxy(proxy, reader)
                                if (text != null && delivered.compareAndSet(false, true)) {
                                    ContextCompat.getMainExecutor(context).execute {
                                        onDecoded(text)
                                    }
                                }
                            } finally {
                                proxy.close()
                            }
                        }
                    }

                runCatching {
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}

private fun decodeProxy(proxy: ImageProxy, reader: MultiFormatReader): String? {
    val plane = proxy.planes.firstOrNull() ?: return null
    val buffer = plane.buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val source = PlanarYUVLuminanceSource(
        bytes,
        proxy.width,
        proxy.height,
        0,
        0,
        proxy.width,
        proxy.height,
        false
    )
    return try {
        reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
    } catch (_: Exception) {
        null
    } finally {
        reader.reset()
    }
}

sealed class PendingQrAction {
    data class AddIou(val payload: QrPayload.NewIouRequest, val alreadyExists: Boolean) : PendingQrAction()
    data class ApplyPayment(
        val payload: QrPayload.PaymentRequest,
        val matched: IouWithDetails?,
        val alreadyApplied: Boolean
    ) : PendingQrAction()
    data class Error(val message: String) : PendingQrAction()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrConfirmSheet(
    action: PendingQrAction,
    onDismiss: () -> Unit,
    onConfirmNewIou: (QrPayload.NewIouRequest, String) -> Unit,
    onConfirmPayment: (QrPayload.PaymentRequest, IouWithDetails, Boolean) -> Unit
) {
    val colors = Nivra.colors
    val currency = Nivra.currency
    val spec = Nivra.spec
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            when (action) {
                is PendingQrAction.Error -> {
                    NivraStatusBadge(label = "SCAN ERROR", color = colors.expense)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = action.message,
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(18.dp))
                    NivraPrimaryButton(text = "CLOSE", onClick = onDismiss)
                }

                is PendingQrAction.AddIou -> {
                    val p = action.payload
                    val flipped = p.receiverDirection
                    var localName by remember(p.ref) { mutableStateOf(p.senderName) }
                    val accent = if (flipped == IouDirection.THEY_OWE_ME) colors.owedToMe else colors.iOwe

                    NivraStatusBadge(
                        label = if (flipped == IouDirection.THEY_OWE_ME) "THEY OWE YOU" else "YOU OWE THEM",
                        color = accent
                    )
                    Spacer(Modifier.height(12.dp))
                    AmountText(
                        amountPaise = p.amountPaise,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(Modifier.height(8.dp))
                    NivraCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = p.reason, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                            Text(
                                text = p.dueEpochDay?.let { "Due ${DateUtils.formatShortDate(it)}" } ?: "No due date",
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (action.alreadyExists) {
                        Text(
                            text = "This IOU is already linked on your phone.",
                            color = colors.warning,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(14.dp))
                        NivraPrimaryButton(text = "CLOSE", onClick = onDismiss)
                    } else {
                        NivraTextField(
                            value = localName,
                            onValueChange = { if (it.length <= 60) localName = it },
                            label = "Save under name",
                            placeholder = "Friend's name"
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NivraSecondaryButton(
                                text = "Cancel",
                                tint = colors.textSecondary,
                                outlined = true,
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f)
                            )
                            NivraPrimaryButton(
                                text = "ADD IOU",
                                containerColor = accent,
                                enabled = localName.isNotBlank(),
                                onClick = { onConfirmNewIou(p, localName.trim()) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                is PendingQrAction.ApplyPayment -> {
                    val p = action.payload
                    val matched = action.matched
                    when {
                        matched == null -> {
                            NivraStatusBadge(label = "NOT FOUND", color = colors.expense)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "No matching IOU found for ref ${p.ref}. Scan the original IOU QR first.",
                                fontSize = 15.sp,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(18.dp))
                            NivraPrimaryButton(text = "CLOSE", onClick = onDismiss)
                        }
                        action.alreadyApplied -> {
                            NivraStatusBadge(label = "DUPLICATE", color = colors.warning)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "This settlement QR was already applied to ${matched.person.name}'s IOU.",
                                fontSize = 15.sp,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(18.dp))
                            NivraPrimaryButton(text = "CLOSE", onClick = onDismiss)
                        }
                        p.amountPaise > matched.remainingPaise -> {
                            NivraStatusBadge(label = "AMOUNT TOO HIGH", color = colors.expense)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "QR payment (${MoneyFormatter.format(p.amountPaise, currency)}) exceeds remaining balance (${MoneyFormatter.format(matched.remainingPaise, currency)}).",
                                fontSize = 15.sp,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(18.dp))
                            NivraPrimaryButton(text = "CLOSE", onClick = onDismiss)
                        }
                        else -> {
                            val newRemaining = matched.remainingPaise - p.amountPaise
                            var alsoRecordTx by remember(p.nonce) { mutableStateOf(false) }
                            NivraStatusBadge(label = "SETTLEMENT QR", color = colors.income)
                            Spacer(Modifier.height(12.dp))
                            AmountText(
                                amountPaise = p.amountPaise,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.income
                            )
                            Spacer(Modifier.height(8.dp))
                            NivraCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${matched.person.name} · ${matched.iou.reason}",
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Remaining: ${MoneyFormatter.format(matched.remainingPaise, currency)} → ${MoneyFormatter.format(newRemaining, currency)}",
                                        fontSize = 13.sp,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = alsoRecordTx,
                                    onCheckedChange = { alsoRecordTx = it }
                                )
                                Text(
                                    text = if (matched.iou.direction == IouDirection.THEY_OWE_ME) {
                                        "Also add to available balance as income"
                                    } else {
                                        "Also deduct from available balance as expense"
                                    },
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                NivraSecondaryButton(
                                    text = "Cancel",
                                    tint = colors.textSecondary,
                                    outlined = true,
                                    onClick = onDismiss,
                                    modifier = Modifier.weight(1f)
                                )
                                NivraPrimaryButton(
                                    text = "DEDUCT",
                                    containerColor = colors.income,
                                    onClick = { onConfirmPayment(p, matched, alsoRecordTx) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
