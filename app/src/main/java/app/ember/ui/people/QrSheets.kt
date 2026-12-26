package app.ember.ui.people

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.ember.core.date.DateUtils
import app.ember.core.money.MoneyFormatter
import app.ember.core.qr.IouQrCodec
import app.ember.core.qr.QrBitmapGenerator
import app.ember.core.qr.QrDecoder
import app.ember.core.qr.QrPayload
import app.ember.domain.model.IouDirection
import app.ember.domain.model.IouWithDetails
import app.ember.ui.components.AmountText
import app.ember.ui.components.EmberCard
import app.ember.ui.components.EmberChip
import app.ember.ui.components.EmberPrimaryButton
import app.ember.ui.components.EmberSecondaryButton
import app.ember.ui.components.EmberStatusBadge
import app.ember.ui.components.EmberTextField
import app.ember.ui.components.TopBarIconAction
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

enum class QrShareMode {
    NEW_IOU,
    SETTLEMENT
}

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrShareSheet(
    item: IouWithDetails,
    initialMode: QrShareMode,
    savedDisplayName: String,
    onSaveDisplayName: (String) -> Unit,
    ensureRef: suspend () -> String,
    onDismiss: () -> Unit
) {
    val colors = Ember.colors
    val currency = Ember.currency
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var ref by remember(item.iou.id) { mutableStateOf(item.iou.externalRef) }
    // Keep typing buffer independent so trimming in DataStore never erases spaces mid-name
    var myName by remember(item.iou.id) { mutableStateOf(savedDisplayName) }
    var settleAmountInput by remember(item.iou.id, item.remainingPaise) {
        mutableStateOf(MoneyFormatter.toEditableAmount(item.remainingPaise))
    }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(item.iou.id) {
        if (ref.isNullOrBlank()) {
            ref = ensureRef()
        }
    }

    LaunchedEffect(myName) {
        delay(250)
        onSaveDisplayName(myName)
    }

    val settlePaise = MoneyFormatter.parseExpressionToMinorUnits(settleAmountInput)
    val settleNonce = remember(item.iou.id, settlePaise) { IouQrCodec.newNonce() }
    val effectiveSender = myName.trim().ifEmpty { "Ember user" }

    LaunchedEffect(ref, mode, settlePaise, settleNonce, effectiveSender) {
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
                .verticalScroll(rememberScrollState())
                .displayCutoutPadding()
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
                    "Have ${item.person.name} scan this in Ember to add the linked IOU."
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
                    EmberChip(
                        label = "Share IOU",
                        selected = mode == QrShareMode.NEW_IOU,
                        onClick = { mode = QrShareMode.NEW_IOU },
                        modifier = Modifier.weight(1f)
                    )
                    EmberChip(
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
                EmberTextField(
                    value = myName,
                    onValueChange = { if (it.length <= 40) myName = it },
                    label = "Your name (shown to scanner)",
                    placeholder = "Your name"
                )
            } else {
                Spacer(Modifier.height(12.dp))
                EmberTextField(
                    value = settleAmountInput,
                    onValueChange = {
                        settleAmountInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' || ch == '+' || ch == '-' }
                    },
                    label = "Amount to deduct",
                    placeholder = MoneyFormatter.toEditableAmount(item.remainingPaise),
                    prefix = currency.symbol,
                    error = amountError,
                    keyboardType = KeyboardType.Text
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
                        contentDescription = "Ember QR Code",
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
            EmberPrimaryButton(text = "DONE", onClick = onDismiss)
        }
    }
}

@Composable
fun QrScannerOverlay(
    onSuppressAutoLock: () -> Unit,
    onResult: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val colors = Ember.colors
    val isLightAppearance = Ember.spec.isLightAppearance
    val scope = rememberCoroutineScope()
    val latestOnResult by rememberUpdatedState(onResult)
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    BackHandler { latestOnDismiss() }

    // Keep system bar icons light over the dark camera viewport even when using Light theme
    DisposableEffect(isLightAppearance) {
        val window = context.findActivityWindow()
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = isLightAppearance
            controller?.isAppearanceLightNavigationBars = isLightAppearance
        }
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }
    var hasFlash by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var galleryError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            galleryError = null
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        QrDecoder.decodeBitmapFromUri(context, uri)
                    }
                }
                result.onSuccess { raw ->
                    if (raw != null) {
                        latestOnResult(raw)
                    } else {
                        galleryError = "No QR code found in selected image."
                    }
                }.onFailure {
                    galleryError = "Could not read selected image."
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            onSuppressAutoLock()
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(torchEnabled, boundCamera) {
        runCatching {
            boundCamera?.cameraControl?.enableTorch(torchEnabled)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        if (hasPermission) {
            CameraQrPreview(
                onDecoded = onResult,
                onCameraReady = { cam ->
                    boundCamera = cam
                    hasFlash = cam.cameraInfo.hasFlashUnit()
                }
            )
            // Targeting frame
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(250.dp)
                    .border(2.5.dp, colors.primary, RoundedCornerShape(24.dp))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.35f to Color.Black.copy(alpha = 0.72f),
                            1f to Color.Black.copy(alpha = 0.92f)
                        )
                    )
                    .navigationBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 24.dp, vertical = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (galleryError != null) {
                        Text(
                            text = galleryError!!,
                            fontFamily = InterFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = colors.expense,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = "Point at an Ember IOU or Settlement QR",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "100% offline ZXing QR scanner · nothing leaves your device.",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (hasFlash) {
                            EmberSecondaryButton(
                                text = if (torchEnabled) "Flash On" else "Flash",
                                icon = EmberIconKind.SPARKLE,
                                tint = if (torchEnabled) colors.primary else Color.White,
                                outlined = true,
                                onClick = { torchEnabled = !torchEnabled },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        EmberSecondaryButton(
                            text = "Scan Gallery",
                            icon = EmberIconKind.QR,
                            tint = Color.White,
                            outlined = true,
                            onClick = {
                                onSuppressAutoLock()
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .displayCutoutPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 64.dp),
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
                    text = "Grant camera access to scan live QR codes, or pick a QR screenshot from gallery.",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
                if (galleryError != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(text = galleryError!!, color = colors.expense, fontSize = 13.sp)
                }
                Spacer(Modifier.height(22.dp))
                EmberPrimaryButton(
                    text = "ALLOW CAMERA",
                    onClick = {
                        onSuppressAutoLock()
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                )
                Spacer(Modifier.height(10.dp))
                EmberSecondaryButton(
                    text = "Pick QR image from Gallery",
                    icon = EmberIconKind.QR,
                    tint = colors.primary,
                    outlined = true,
                    onClick = {
                        onSuppressAutoLock()
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(14.dp)
        ) {
            TopBarIconAction(
                icon = EmberIconKind.CLOSE,
                contentDescription = "Close scanner",
                tint = Color.White,
                onClick = onDismiss
            )
        }
    }
}

private tailrec fun Context.findActivityWindow(): android.view.Window? = when (this) {
    is Activity -> window
    is ContextWrapper -> baseContext.findActivityWindow()
    else -> null
}

@Composable
private fun CameraQrPreview(
    onDecoded: (String) -> Unit,
    onCameraReady: (Camera) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnDecoded by rememberUpdatedState(onDecoded)
    val latestOnCameraReady by rememberUpdatedState(onCameraReady)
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
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { imgAnalysis ->
                        imgAnalysis.setAnalyzer(executor) { proxy ->
                            try {
                                if (!delivered.get()) {
                                    val raw = QrDecoder.decodeImageProxy(proxy)
                                    if (raw != null && delivered.compareAndSet(false, true)) {
                                        ContextCompat.getMainExecutor(context).execute {
                                            latestOnDecoded(raw)
                                        }
                                    }
                                }
                            } finally {
                                proxy.close()
                            }
                        }
                    }

                runCatching {
                    provider.unbindAll()
                    val cam = provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )
                    latestOnCameraReady(cam)
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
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

@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrConfirmSheet(
    action: PendingQrAction,
    onDismiss: () -> Unit,
    onConfirmNewIou: (QrPayload.NewIouRequest, String) -> Unit,
    onConfirmPayment: (QrPayload.PaymentRequest, IouWithDetails, Boolean) -> Unit
) {
    val colors = Ember.colors
    val currency = Ember.currency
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
                .padding(bottom = 26.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            when (action) {
                is PendingQrAction.Error -> {
                    EmberStatusBadge(label = "SCAN ERROR", color = colors.expense)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = action.message,
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(18.dp))
                    EmberPrimaryButton(text = "CLOSE", onClick = onDismiss)
                }

                is PendingQrAction.AddIou -> {
                    val p = action.payload
                    val flipped = p.receiverDirection
                    var localName by remember(p.ref) { mutableStateOf(p.senderName) }
                    val accent = if (flipped == IouDirection.THEY_OWE_ME) colors.owedToMe else colors.iOwe

                    EmberStatusBadge(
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
                    EmberCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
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
                        EmberPrimaryButton(text = "CLOSE", onClick = onDismiss)
                    } else {
                        EmberTextField(
                            value = localName,
                            onValueChange = { if (it.length <= 60) localName = it },
                            label = "Save under name",
                            placeholder = "Friend's name"
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            EmberSecondaryButton(
                                text = "Cancel",
                                tint = colors.textSecondary,
                                outlined = true,
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f)
                            )
                            EmberPrimaryButton(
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
                            EmberStatusBadge(label = "NOT FOUND", color = colors.expense)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "No matching IOU found for ref ${p.ref}. Scan the original IOU QR first.",
                                fontSize = 15.sp,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(18.dp))
                            EmberPrimaryButton(text = "CLOSE", onClick = onDismiss)
                        }
                        action.alreadyApplied -> {
                            EmberStatusBadge(label = "DUPLICATE", color = colors.warning)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "This settlement QR was already applied to ${matched.person.name}'s IOU.",
                                fontSize = 15.sp,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(18.dp))
                            EmberPrimaryButton(text = "CLOSE", onClick = onDismiss)
                        }
                        p.amountPaise > matched.remainingPaise -> {
                            EmberStatusBadge(label = "AMOUNT TOO HIGH", color = colors.expense)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "QR payment (${MoneyFormatter.format(p.amountPaise, currency)}) exceeds remaining balance (${MoneyFormatter.format(matched.remainingPaise, currency)}).",
                                fontSize = 15.sp,
                                color = colors.textPrimary
                            )
                            Spacer(Modifier.height(18.dp))
                            EmberPrimaryButton(text = "CLOSE", onClick = onDismiss)
                        }
                        else -> {
                            val newRemaining = matched.remainingPaise - p.amountPaise
                            var alsoRecordTx by remember(p.nonce) { mutableStateOf(false) }
                            EmberStatusBadge(label = "SETTLEMENT QR", color = colors.income)
                            Spacer(Modifier.height(12.dp))
                            AmountText(
                                amountPaise = p.amountPaise,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.income
                            )
                            Spacer(Modifier.height(8.dp))
                            EmberCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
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
                                EmberSecondaryButton(
                                    text = "Cancel",
                                    tint = colors.textSecondary,
                                    outlined = true,
                                    onClick = onDismiss,
                                    modifier = Modifier.weight(1f)
                                )
                                EmberPrimaryButton(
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
