package app.nivra.ui.settings

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import app.nivra.BuildConfig
import app.nivra.core.date.DateUtils
import app.nivra.core.money.MoneyFormatter
import app.nivra.core.security.BiometricAvailability
import app.nivra.core.security.BiometricHelper
import app.nivra.domain.model.AppCurrency
import app.nivra.domain.model.AppLockMode
import app.nivra.domain.model.AppTheme
import app.nivra.ui.components.NivraCard
import app.nivra.ui.components.NivraStatusBadge
import app.nivra.ui.components.NivraTextField
import app.nivra.ui.components.NivraTopBar
import app.nivra.ui.components.SectionDivider
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.expressiveGroupShape
import app.nivra.ui.theme.themeSpecFor
import java.time.LocalDate

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onSuppressAutoLock: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val prefs by viewModel.preferences.collectAsState()
    val pendingImport by viewModel.pendingImport.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val spec = Nivra.spec
    val colors = spec.colors
    val isExpressive = spec.isExpressive

    var showEditBalance by remember { mutableStateOf(false) }
    var balanceInput by remember { mutableStateOf("") }
    var balanceError by remember { mutableStateOf<String?>(null) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showPinSetup by remember { mutableStateOf(false) }
    var pinFirst by remember { mutableStateOf("") }
    var pinConfirm by remember { mutableStateOf("") }
    var pinAllowBio by remember { mutableStateOf(true) }
    var pinError by remember { mutableStateOf<String?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.previewImport(uri)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NivraTopBar(
            titleContent = {
                Text(
                    text = "Settings",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = colors.textPrimary
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = if (spec.useGlassBackdrop) 156.dp else 108.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (statusMessage != null) {
                item(key = "status_banner") {
                    val msg = statusMessage!!
                    NivraCard(
                        containerColor = (if (msg.isError) colors.expense else colors.income).copy(alpha = 0.14f),
                        accentBorderColor = if (isExpressive) null else (if (msg.isError) colors.expense else colors.income).copy(alpha = 0.5f),
                        contentPadding = 12.dp,
                        onClick = viewModel::clearMessage
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = msg.text,
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Dismiss",
                                fontFamily = InterFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (msg.isError) colors.expense else colors.income
                            )
                        }
                    }
                }
            }

            // APPEARANCE
            item(key = "theme_hdr") {
                SectionDivider(label = "APPEARANCE")
            }

            item(key = "themes") {
                Column(verticalArrangement = Arrangement.spacedBy(if (isExpressive) 3.dp else 10.dp)) {
                    AppTheme.entries.forEachIndexed { idx, themeOption ->
                        ThemePreviewCard(
                            option = themeOption,
                            selected = prefs.selectedTheme == themeOption,
                            shape = if (isExpressive) expressiveGroupShape(idx, AppTheme.entries.size) else null,
                            onClick = { viewModel.selectTheme(themeOption) }
                        )
                    }
                }
            }

            // FINANCE
            item(key = "finance_hdr") {
                Spacer(Modifier.height(4.dp))
                SectionDivider(label = "FINANCE")
            }

            item(key = "finance_group") {
                Column(verticalArrangement = Arrangement.spacedBy(if (isExpressive) 3.dp else 10.dp)) {
                    NivraCard(
                        shape = if (isExpressive) expressiveGroupShape(0, 2) else null,
                        onClick = {
                            balanceInput = MoneyFormatter.toEditableAmount(prefs.openingBalancePaise)
                            balanceError = null
                            showEditBalance = true
                        },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NivraIcon(kind = NivraIconKind.WALLET, tint = colors.primary, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Opening balance",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Tap to adjust your starting balance",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            Text(
                                text = MoneyFormatter.format(prefs.openingBalancePaise, prefs.selectedCurrency),
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = colors.primary
                            )
                        }
                    }

                    NivraCard(
                        shape = if (isExpressive) expressiveGroupShape(1, 2) else null,
                        onClick = { showCurrencyPicker = true },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NivraIcon(kind = NivraIconKind.INFO, tint = colors.secondary, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Currency",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${prefs.selectedCurrency.displayName} · display format only",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            NivraStatusBadge(label = prefs.selectedCurrency.symbol, color = colors.secondary)
                        }
                    }
                }
            }

            // BACKUP & RESTORE
            item(key = "backup_hdr") {
                Spacer(Modifier.height(4.dp))
                SectionDivider(label = "BACKUP & RESTORE")
            }

            item(key = "backup_group") {
                Column(verticalArrangement = Arrangement.spacedBy(if (isExpressive) 3.dp else 10.dp)) {
                    NivraCard(
                        shape = if (isExpressive) expressiveGroupShape(0, 2) else null,
                        onClick = {
                            onSuppressAutoLock()
                            val date = LocalDate.now().toString()
                            exportLauncher.launch("nivra-backup-$date.json")
                        },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NivraIcon(kind = NivraIconKind.ARROW_UP, tint = colors.income, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Export backup",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Save transactions, people & IOUs as a JSON file",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            NivraIcon(kind = NivraIconKind.CHEVRON_RIGHT, tint = colors.textMuted, size = 16.dp)
                        }
                    }

                    NivraCard(
                        shape = if (isExpressive) expressiveGroupShape(1, 2) else null,
                        onClick = {
                            onSuppressAutoLock()
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NivraIcon(kind = NivraIconKind.ARROW_DOWN, tint = colors.secondary, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Import backup",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Restore data from a previous Nivra backup file",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            NivraIcon(kind = NivraIconKind.CHEVRON_RIGHT, tint = colors.textMuted, size = 16.dp)
                        }
                    }
                }
            }

            // SECURITY & PRIVACY
            item(key = "privacy_hdr") {
                Spacer(Modifier.height(4.dp))
                SectionDivider(label = "SECURITY & PRIVACY")
            }

            item(key = "lock_modes") {
                val modes = AppLockMode.entries
                val totalItems = modes.size + if (prefs.appLockMode == AppLockMode.CUSTOM_PIN) 1 else 0
                Column(verticalArrangement = Arrangement.spacedBy(if (isExpressive) 3.dp else 10.dp)) {
                    modes.forEachIndexed { idx, mode ->
                        val selected = prefs.appLockMode == mode
                        NivraCard(
                            shape = if (isExpressive) expressiveGroupShape(idx, totalItems) else null,
                            accentBorderColor = if (!isExpressive && selected) colors.primary else null,
                            onClick = {
                                when (mode) {
                                    AppLockMode.OFF -> viewModel.disableLock()
                                    AppLockMode.DEVICE_CREDENTIAL -> {
                                        val avail = BiometricHelper.checkDeviceCredentialAvailability(context)
                                        if (avail != BiometricAvailability.AVAILABLE || activity == null) {
                                            viewModel.showMessage(
                                                "No device screen lock found. Set a PIN, pattern, or fingerprint in Android Settings first.",
                                                isError = true
                                            )
                                        } else {
                                            onSuppressAutoLock()
                                            BiometricHelper.authenticate(
                                                activity = activity,
                                                title = "Enable device lock",
                                                subtitle = "Confirm your phone's lock screen",
                                                allowDeviceCredential = true,
                                                onSuccess = { viewModel.enableDeviceCredentialLock() },
                                                onError = {}
                                            )
                                        }
                                    }
                                    AppLockMode.CUSTOM_PIN -> {
                                        pinFirst = ""
                                        pinConfirm = ""
                                        pinError = null
                                        pinAllowBio = BiometricHelper.checkStrongBiometricAvailability(context) == BiometricAvailability.AVAILABLE
                                        showPinSetup = true
                                    }
                                }
                            },
                            contentPadding = 16.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NivraIcon(
                                    kind = NivraIconKind.SHIELD,
                                    tint = if (selected) colors.primary else colors.textSecondary,
                                    size = 20.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.title,
                                        fontFamily = InterFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = mode.subtitle,
                                        fontFamily = InterFont,
                                        fontSize = 12.sp,
                                        color = colors.textSecondary
                                    )
                                }
                                if (selected) {
                                    NivraIcon(kind = NivraIconKind.CHECK, tint = colors.primary, size = 18.dp)
                                }
                            }
                        }
                    }

                    if (prefs.appLockMode == AppLockMode.CUSTOM_PIN) {
                        val canBio = BiometricHelper.checkStrongBiometricAvailability(context) == BiometricAvailability.AVAILABLE
                        NivraCard(
                            shape = if (isExpressive) expressiveGroupShape(totalItems - 1, totalItems) else null,
                            contentPadding = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Fingerprint / face shortcut",
                                        fontFamily = InterFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = if (canBio) "Unlock faster alongside your custom PIN" else "No biometrics enrolled on this device",
                                        fontFamily = InterFont,
                                        fontSize = 12.sp,
                                        color = colors.textMuted
                                    )
                                }
                                Switch(
                                    checked = prefs.allowBiometricWithPin && canBio,
                                    enabled = canBio,
                                    onCheckedChange = viewModel::setAllowBiometricWithPin
                                )
                            }
                        }
                    }
                }
            }

            item(key = "offline_note") {
                NivraCard(contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "100% offline · private by default",
                            fontFamily = InterFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "All financial records live locally inside Nivra's on-device database. Camera is only used when scanning QR codes. Backups never include your PIN hash.",
                            fontFamily = InterFont,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            item(key = "reset") {
                NivraCard(
                    accentBorderColor = if (isExpressive) null else colors.expense.copy(alpha = 0.45f),
                    containerColor = if (isExpressive) colors.expense.copy(alpha = 0.1f) else null,
                    onClick = { confirmReset = true },
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NivraIcon(kind = NivraIconKind.TRASH, tint = colors.expense, size = 20.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reset all local data",
                                fontFamily = InterFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = colors.expense
                            )
                            Text(
                                text = "Clears transactions, people, IOUs & restarts onboarding",
                                fontFamily = InterFont,
                                fontSize = 12.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            item(key = "version") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "NIVRA v${BuildConfig.VERSION_NAME}",
                        fontFamily = if (isExpressive) InterFont else JetBrainsMonoFont,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        color = colors.textMuted
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Personal Money, Simplified.",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        color = colors.textMuted
                    )
                }
            }
        }
    }

    if (showCurrencyPicker) {
        AlertDialog(
            onDismissRequest = { showCurrencyPicker = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Choose currency", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Changes symbol and number grouping only. Amounts are not converted.",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    AppCurrency.entries.forEach { curr ->
                        val selected = curr == prefs.selectedCurrency
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) colors.primaryContainer else colors.surface)
                                .clickable {
                                    viewModel.selectCurrency(curr)
                                    showCurrencyPicker = false
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = curr.symbol,
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = if (selected) colors.onPrimaryContainer else colors.primary,
                                modifier = Modifier.width(30.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = curr.displayName,
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = if (selected) colors.onPrimaryContainer else colors.textPrimary
                                )
                                Text(
                                    text = curr.regionLabel,
                                    fontSize = 11.sp,
                                    color = if (selected) colors.onPrimaryContainer.copy(alpha = 0.75f) else colors.textMuted
                                )
                            }
                            if (selected) {
                                NivraIcon(kind = NivraIconKind.CHECK, tint = if (isExpressive) colors.onPrimaryContainer else colors.primary, size = 18.dp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyPicker = false }) {
                    Text("Close", color = colors.primary)
                }
            }
        )
    }

    if (showPinSetup) {
        val canBio = BiometricHelper.checkStrongBiometricAvailability(context) == BiometricAvailability.AVAILABLE
        AlertDialog(
            onDismissRequest = { showPinSetup = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Set separate Nivra PIN", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    NivraTextField(
                        value = pinFirst,
                        onValueChange = { if (it.length <= 6) { pinFirst = it.filter(Char::isDigit); pinError = null } },
                        label = "New PIN (4–6 digits)",
                        placeholder = "••••",
                        keyboardType = KeyboardType.NumberPassword
                    )
                    NivraTextField(
                        value = pinConfirm,
                        onValueChange = { if (it.length <= 6) { pinConfirm = it.filter(Char::isDigit); pinError = null } },
                        label = "Confirm PIN",
                        placeholder = "••••",
                        error = pinError,
                        keyboardType = KeyboardType.NumberPassword
                    )
                    if (canBio) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Allow fingerprint / face",
                                fontSize = 13.sp,
                                color = colors.textPrimary
                            )
                            Switch(checked = pinAllowBio, onCheckedChange = { pinAllowBio = it })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            pinFirst.length !in 4..6 -> pinError = "Enter 4 to 6 digits"
                            pinFirst != pinConfirm -> pinError = "PINs do not match"
                            else -> {
                                viewModel.enableCustomPinLock(pinFirst, pinAllowBio && canBio)
                                showPinSetup = false
                            }
                        }
                    }
                ) { Text("Save PIN", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showPinSetup = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (pendingImport != null) {
        val payload = pendingImport!!
        AlertDialog(
            onDismissRequest = viewModel::cancelImport,
            containerColor = colors.surfaceElevated,
            title = { Text("Restore backup?", color = colors.textPrimary) },
            text = {
                Text(
                    "This replaces current local data with:\n\n" +
                        "• ${payload.transactions.size} transactions\n" +
                        "• ${payload.people.size} people\n" +
                        "• ${payload.ious.size} IOUs (${payload.iouPayments.size} payments)\n" +
                        "• Opening balance: ${MoneyFormatter.format(payload.openingBalancePaise, payload.currency)}\n" +
                        (if (payload.exportedAtMillis > 0L) "• Exported: ${DateUtils.formatFullDateTime(payload.exportedAtMillis)}" else ""),
                    color = colors.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmImport) {
                    Text("Restore", color = colors.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelImport) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (showEditBalance) {
        AlertDialog(
            onDismissRequest = { showEditBalance = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Update opening balance", color = colors.textPrimary) },
            text = {
                NivraTextField(
                    value = balanceInput,
                    onValueChange = {
                        balanceInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }
                        balanceError = null
                    },
                    label = "Opening balance",
                    placeholder = "25,000",
                    prefix = prefs.selectedCurrency.symbol,
                    error = balanceError,
                    keyboardType = KeyboardType.Decimal
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateOpeningBalance(
                            input = balanceInput,
                            onError = { balanceError = it },
                            onSuccess = { showEditBalance = false }
                        )
                    }
                ) { Text("Save", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showEditBalance = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Reset everything?", color = colors.textPrimary) },
            text = {
                Text(
                    "All transactions, people, IOUs, and payment records will be permanently deleted from this device.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmReset = false; viewModel.resetAllData() }) {
                    Text("Reset", color = colors.expense)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Cancel", color = colors.textPrimary)
                }
            }
        )
    }
}

@Composable
private fun ThemePreviewCard(
    option: AppTheme,
    selected: Boolean,
    shape: Shape? = null,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val preview = themeSpecFor(option, context = context, darkTheme = !Nivra.spec.isLightAppearance)
    val colors = Nivra.colors
    val cardShape = shape ?: RoundedCornerShape(Nivra.spec.cardRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                when {
                    selected && Nivra.spec.isExpressive -> colors.primaryContainer.copy(alpha = 0.72f)
                    Nivra.spec.useGlassBackdrop -> colors.surfaceElevated.copy(alpha = 0.22f)
                    else -> colors.surface
                }
            )
            .then(
                if (!Nivra.spec.isExpressive) {
                    Modifier.border(
                        BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.primary else colors.border
                        ),
                        cardShape
                    )
                } else Modifier
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(preview.colors.background)
                .border(BorderStroke(1.dp, preview.colors.border), RoundedCornerShape(14.dp))
                .padding(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(width = 18.dp, height = 8.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(preview.colors.primary)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(width = 12.dp, height = 12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(preview.colors.secondary)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(width = 14.dp, height = 16.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        if (preview.useGlassBackdrop) Color.White.copy(alpha = 0.28f)
                        else preview.colors.surfaceElevated
                    )
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = option.title,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = colors.textPrimary
                )
                NivraStatusBadge(label = option.badge, color = if (selected) colors.primary else colors.textMuted)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = option.subtitle,
                fontFamily = InterFont,
                fontSize = 12.sp,
                color = colors.textSecondary
            )
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            NivraIcon(kind = NivraIconKind.CHECK, tint = colors.primary, size = 18.dp)
        }
    }
}
