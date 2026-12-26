package app.ember.ui.security

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.core.security.PinHasher
import app.ember.domain.model.AppLockMode
import app.ember.ui.components.EmberBackdrop
import app.ember.ui.components.EmberPrimaryButton
import app.ember.ui.icons.EmberIcon
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.icons.EmberLogoMark
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun LockScreen(
    mode: AppLockMode,
    storedPinHash: String,
    storedPinSalt: String,
    allowBiometricWithPin: Boolean,
    canUseBiometric: Boolean,
    persistedFailedAttempts: Int,
    persistedLockoutUntilMillis: Long,
    title: String = "Ember is locked",
    onCancel: (() -> Unit)? = null,
    onRecordFailedPin: suspend () -> Pair<Int, Long>,
    onClearLockout: suspend () -> Unit,
    onRequestBiometric: () -> Unit,
    onUnlocked: () -> Unit
) {
    val colors = Ember.colors
    val spec = Ember.spec
    val scope = rememberCoroutineScope()

    var input by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var remainingLockoutSec by remember { mutableIntStateOf(0) }
    val shakeOffset = remember { Animatable(0f) }

    BackHandler(enabled = onCancel != null) {
        onCancel?.invoke()
    }

    LaunchedEffect(persistedLockoutUntilMillis) {
        while (persistedLockoutUntilMillis > System.currentTimeMillis()) {
            remainingLockoutSec = ((persistedLockoutUntilMillis - System.currentTimeMillis()) / 1000L).toInt() + 1
            delay(400)
        }
        remainingLockoutSec = 0
    }

    LaunchedEffect(mode, canUseBiometric, allowBiometricWithPin) {
        if (mode == AppLockMode.DEVICE_CREDENTIAL ||
            (mode == AppLockMode.CUSTOM_PIN && allowBiometricWithPin && canUseBiometric)
        ) {
            onRequestBiometric()
        }
    }

    fun triggerWrongPin() {
        input = ""
        scope.launch {
            val (attempts, until) = onRecordFailedPin()
            errorMsg = if (until > System.currentTimeMillis()) {
                "Too many attempts. Wait 30 seconds."
            } else {
                "Incorrect PIN (${5 - attempts} tries left)"
            }
            listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    fun verifyCurrentInput() {
        if (remainingLockoutSec > 0 || input.length < 4) return
        val ok = PinHasher.verifyPin(input, storedPinHash, storedPinSalt)
        if (ok) {
            errorMsg = null
            scope.launch {
                onClearLockout()
                onUnlocked()
            }
        } else {
            triggerWrongPin()
        }
    }

    EmberBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val minScreenHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minScreenHeight)
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .displayCutoutPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                EmberLogoMark(size = 54.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                text = title,
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = colors.textPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (mode == AppLockMode.DEVICE_CREDENTIAL) {
                    "Unlock with your device screen lock"
                } else {
                    "Enter your Ember PIN to continue"
                },
                fontFamily = InterFont,
                fontSize = 14.sp,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )

                if (mode == AppLockMode.DEVICE_CREDENTIAL) {
                    Spacer(Modifier.height(32.dp))
                    Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.primaryContainer)
                        .clickable(onClick = onRequestBiometric),
                    contentAlignment = Alignment.Center
                ) {
                    EmberIcon(
                        kind = EmberIconKind.SHIELD,
                        tint = if (spec.isExpressive) colors.onPrimaryContainer else colors.primary,
                        size = 38.dp
                    )
                }
                Spacer(Modifier.height(28.dp))
                EmberPrimaryButton(
                    text = "UNLOCK",
                    icon = EmberIconKind.SHIELD,
                    onClick = onRequestBiometric
                )
                    if (onCancel != null) {
                        Spacer(Modifier.height(10.dp))
                        TextButton(onClick = onCancel) {
                            Text("Cancel", color = colors.textSecondary, fontFamily = InterFont)
                        }
                    }
                } else {
                Spacer(Modifier.height(28.dp))

                Row(
                    modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val dotCount = maxOf(4, input.length)
                    repeat(dotCount) { idx ->
                        val filled = idx < input.length
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (filled) colors.primary else colors.surfaceElevated)
                                .border(1.dp, if (filled) colors.primary else colors.border, CircleShape)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = when {
                        remainingLockoutSec > 0 -> "Locked · try again in ${remainingLockoutSec}s"
                        errorMsg != null -> errorMsg!!
                        persistedFailedAttempts > 0 -> "${5 - persistedFailedAttempts} attempts remaining"
                        else -> "4–6 digits"
                    },
                    fontFamily = if (spec.isExpressive) InterFont else JetBrainsMonoFont,
                    fontSize = 12.sp,
                    color = if (errorMsg != null || remainingLockoutSec > 0) colors.expense else colors.textMuted
                )

                Spacer(Modifier.height(24.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("BIO", "0", "DEL")
                )
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "BIO" -> {
                                        if (allowBiometricWithPin && canUseBiometric) {
                                            KeypadKey(
                                                onClick = onRequestBiometric,
                                                subtle = true
                                            ) {
                                                EmberIcon(
                                                    kind = EmberIconKind.SHIELD,
                                                    tint = colors.primary,
                                                    size = 24.dp
                                                )
                                            }
                                        } else {
                                            Spacer(Modifier.size(72.dp))
                                        }
                                    }
                                    "DEL" -> {
                                        KeypadKey(
                                            onClick = {
                                                if (input.isNotEmpty()) {
                                                    input = input.dropLast(1)
                                                    errorMsg = null
                                                }
                                            },
                                            subtle = true
                                        ) {
                                            EmberIcon(
                                                kind = EmberIconKind.BACK,
                                                tint = colors.textPrimary,
                                                size = 22.dp
                                            )
                                        }
                                    }
                                    else -> {
                                        KeypadKey(
                                            onClick = {
                                                if (remainingLockoutSec == 0 && input.length < 6) {
                                                    input += key
                                                    errorMsg = null
                                                }
                                            }
                                        ) {
                                            Text(
                                                text = key,
                                                fontFamily = InterFont,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 24.sp,
                                                color = colors.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                EmberPrimaryButton(
                    text = "UNLOCK",
                    enabled = input.length >= 4 && remainingLockoutSec == 0,
                    onClick = ::verifyCurrentInput
                )
                if (onCancel != null) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onCancel) {
                        Text("Cancel", color = colors.textSecondary, fontFamily = InterFont)
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun KeypadKey(
    onClick: () -> Unit,
    subtle: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = Ember.colors
    val spec = Ember.spec
    val shape = if (spec.isExpressive) CircleShape else RoundedCornerShape(18.dp)

    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(shape)
            .background(if (subtle) colors.surfaceSubtle else colors.surface)
            .then(
                if (!spec.isExpressive) Modifier.border(BorderStroke(1.dp, colors.border), shape)
                else Modifier
            )
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
