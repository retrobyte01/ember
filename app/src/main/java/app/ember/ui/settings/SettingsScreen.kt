package app.ember.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import app.ember.BuildConfig
import app.ember.core.date.DateUtils
import app.ember.core.money.MoneyFormatter
import app.ember.core.security.BiometricAvailability
import app.ember.core.security.BiometricHelper
import app.ember.domain.model.AppCurrency
import app.ember.domain.model.AppLauncherIcon
import app.ember.domain.model.AppLockMode
import app.ember.domain.model.AppTheme
import app.ember.ui.components.EmberCard
import app.ember.ui.components.EmberStatusBadge
import app.ember.ui.components.EmberTextField
import app.ember.ui.components.EmberTopBar
import app.ember.ui.components.SectionDivider
import app.ember.ui.icons.EmberBotMascot
import app.ember.ui.icons.EmberIcon
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember
import app.ember.ui.theme.expressiveGroupShape
import app.ember.ui.theme.themeSpecFor
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onSuppressAutoLock: () -> Unit = {},
    onRequireAuth: (onAuthorized: () -> Unit) -> Unit = { it() }
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val prefs by viewModel.preferences.collectAsState()
    val pendingImport by viewModel.pendingImport.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val selectedIcon by viewModel.selectedLauncherIcon.collectAsState()
    val spec = Ember.spec
    val colors = spec.colors
    val isExpressive = spec.isExpressive

    LaunchedEffect(Unit) {
        viewModel.loadCurrentIcon(context)
    }

    var showEditBalance by remember { mutableStateOf(false) }
    var balanceInput by remember { mutableStateOf("") }
    var balanceError by remember { mutableStateOf<String?>(null) }

    var showEditBudget by remember { mutableStateOf(false) }
    var budgetInput by remember { mutableStateOf("") }
    var budgetError by remember { mutableStateOf<String?>(null) }

    var showEditDisplayName by remember { mutableStateOf(false) }
    var displayNameInput by remember { mutableStateOf("") }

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

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) viewModel.exportCsv(uri)
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) viewModel.exportPdfStatement(uri, DateUtils.currentYearMonth())
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.previewImport(uri)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        EmberTopBar(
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (statusMessage != null) {
                item(key = "status_banner") {
                    val msg = statusMessage!!
                    EmberCard(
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

            // APP ICON & NAME (6 options)
            item(key = "icon_hdr") {
                Spacer(Modifier.height(4.dp))
                SectionDivider(label = "APP ICON & NAME")
            }

            item(key = "icons") {
                EmberCard(contentPadding = 14.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Choose home screen icon & label",
                            fontFamily = InterFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.textSecondary
                        )
                        val icons = AppLauncherIcon.entries
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            icons.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { option ->
                                        LauncherIconTile(
                                            option = option,
                                            selected = (selectedIcon ?: AppLauncherIcon.EMBER_BOT) == option,
                                            onClick = { viewModel.selectLauncherIcon(context, option) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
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
                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(0, 4) else null,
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
                            EmberIcon(kind = EmberIconKind.WALLET, tint = colors.primary, size = 20.dp)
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
                                    text = "Starting cash before transactions",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            Text(
                                text = if (prefs.hideBalances) "${prefs.selectedCurrency.symbol} ••••"
                                else MoneyFormatter.format(prefs.openingBalancePaise, prefs.selectedCurrency),
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = colors.primary
                            )
                        }
                    }

                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(1, 4) else null,
                        onClick = {
                            budgetInput = if (prefs.monthlyBudgetPaise > 0L) {
                                MoneyFormatter.toEditableAmount(prefs.monthlyBudgetPaise)
                            } else ""
                            budgetError = null
                            showEditBudget = true
                        },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmberIcon(kind = EmberIconKind.STATS, tint = colors.warning, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Monthly spending budget",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Shows remaining daily allowance on Home",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            Text(
                                text = when {
                                    prefs.monthlyBudgetPaise <= 0L -> "Off"
                                    prefs.hideBalances -> "${prefs.selectedCurrency.symbol} ••••"
                                    else -> MoneyFormatter.format(prefs.monthlyBudgetPaise, prefs.selectedCurrency)
                                },
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (prefs.monthlyBudgetPaise > 0L) colors.warning else colors.textMuted
                            )
                        }
                    }

                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(2, 4) else null,
                        onClick = { showCurrencyPicker = true },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmberIcon(kind = EmberIconKind.INFO, tint = colors.secondary, size = 20.dp)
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
                            EmberStatusBadge(label = prefs.selectedCurrency.symbol, color = colors.secondary)
                        }
                    }

                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(3, 4) else null,
                        onClick = {
                            displayNameInput = prefs.displayName
                            showEditDisplayName = true
                        },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmberIcon(kind = EmberIconKind.PEOPLE, tint = colors.owedToMe, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Your QR name",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Shown to friends when they scan your QR",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            Text(
                                text = prefs.displayName.ifBlank { "Not set" },
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // BACKUP & EXPORT
            item(key = "backup_hdr") {
                Spacer(Modifier.height(4.dp))
                SectionDivider(label = "BACKUP & EXPORT")
            }

            item(key = "backup_group") {
                Column(verticalArrangement = Arrangement.spacedBy(if (isExpressive) 3.dp else 10.dp)) {
                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(0, 4) else null,
                        onClick = {
                            onRequireAuth {
                                onSuppressAutoLock()
                                exportLauncher.launch("ember-backup-${LocalDate.now()}.json")
                            }
                        },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmberIcon(kind = EmberIconKind.ARROW_UP, tint = colors.income, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Export JSON backup",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Full backup including IOUs, budgets & recurring rules",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            EmberIcon(kind = EmberIconKind.CHEVRON_RIGHT, tint = colors.textMuted, size = 16.dp)
                        }
                    }

                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(1, 4) else null,
                        onClick = {
                            onRequireAuth {
                                onSuppressAutoLock()
                                exportPdfLauncher.launch("ember-statement-${DateUtils.currentYearMonth()}.pdf")
                            }
                        },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmberIcon(kind = EmberIconKind.STATS, tint = colors.secondary, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Export PDF statement",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Printable A4 monthly summary, categories & ledger",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            EmberIcon(kind = EmberIconKind.CHEVRON_RIGHT, tint = colors.textMuted, size = 16.dp)
                        }
                    }

                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(2, 4) else null,
                        onClick = {
                            onRequireAuth {
                                onSuppressAutoLock()
                                exportCsvLauncher.launch("ember-transactions-${LocalDate.now()}.csv")
                            }
                        },
                        contentPadding = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EmberIcon(kind = EmberIconKind.HISTORY, tint = colors.primary, size = 20.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Export CSV spreadsheet",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Formula-safe CSV for Excel or Google Sheets",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            EmberIcon(kind = EmberIconKind.CHEVRON_RIGHT, tint = colors.textMuted, size = 16.dp)
                        }
                    }

                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(3, 4) else null,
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
                            EmberIcon(kind = EmberIconKind.ARROW_DOWN, tint = colors.secondary, size = 20.dp)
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
                                    text = "Restore data from an Ember JSON backup",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                            EmberIcon(kind = EmberIconKind.CHEVRON_RIGHT, tint = colors.textMuted, size = 16.dp)
                        }
                    }
                }
            }

            // SECURITY & PRIVACY
            item(key = "privacy_hdr") {
                Spacer(Modifier.height(4.dp))
                SectionDivider(label = "SECURITY & PRIVACY")
            }

            item(key = "vault_status") {
                EmberCard(
                    accentBorderColor = if (isExpressive) null else colors.income.copy(alpha = 0.45f),
                    containerColor = if (isExpressive) colors.secondaryContainer.copy(alpha = 0.45f) else null,
                    contentPadding = 14.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EmberIcon(kind = EmberIconKind.SHIELD, tint = colors.income, size = 18.dp)
                            Text(
                                text = "Local Vault Encrypted",
                                fontFamily = InterFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = colors.textPrimary
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EmberStatusBadge(label = "SQLCIPHER AES-256", color = colors.income)
                            EmberStatusBadge(label = "ANDROID KEYSTORE", color = colors.secondary)
                            EmberStatusBadge(label = "NO CLOUD BACKUP", color = colors.primary)
                            if (prefs.flagSecureEnabled) {
                                EmberStatusBadge(label = "SCREEN SHIELD", color = colors.warning)
                            }
                        }
                    }
                }
            }

            item(key = "lock_modes") {
                val modes = AppLockMode.entries
                val extraRows = (if (prefs.appLockMode == AppLockMode.CUSTOM_PIN) 1 else 0) + 2
                val totalItems = modes.size + extraRows
                var curIdx = 0

                Column(verticalArrangement = Arrangement.spacedBy(if (isExpressive) 3.dp else 10.dp)) {
                    modes.forEach { mode ->
                        val idx = curIdx++
                        val selected = prefs.appLockMode == mode
                        EmberCard(
                            shape = if (isExpressive) expressiveGroupShape(idx, totalItems) else null,
                            accentBorderColor = if (!isExpressive && selected) colors.primary else null,
                            onClick = {
                                if (prefs.appLockMode != AppLockMode.OFF && mode != prefs.appLockMode) {
                                    onRequireAuth {
                                        applyLockMode(
                                            mode = mode,
                                            context = context,
                                            activity = activity,
                                            viewModel = viewModel,
                                            onSuppressAutoLock = onSuppressAutoLock,
                                            onOpenPinSetup = {
                                                pinFirst = ""
                                                pinConfirm = ""
                                                pinError = null
                                                pinAllowBio = BiometricHelper.checkStrongBiometricAvailability(context) == BiometricAvailability.AVAILABLE
                                                showPinSetup = true
                                            }
                                        )
                                    }
                                } else {
                                    applyLockMode(
                                        mode = mode,
                                        context = context,
                                        activity = activity,
                                        viewModel = viewModel,
                                        onSuppressAutoLock = onSuppressAutoLock,
                                        onOpenPinSetup = {
                                            pinFirst = ""
                                            pinConfirm = ""
                                            pinError = null
                                            pinAllowBio = BiometricHelper.checkStrongBiometricAvailability(context) == BiometricAvailability.AVAILABLE
                                            showPinSetup = true
                                        }
                                    )
                                }
                            },
                            contentPadding = 16.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                EmberIcon(
                                    kind = EmberIconKind.SHIELD,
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
                                    EmberIcon(kind = EmberIconKind.CHECK, tint = colors.primary, size = 18.dp)
                                }
                            }
                        }
                    }

                    if (prefs.appLockMode == AppLockMode.CUSTOM_PIN) {
                        val idx = curIdx++
                        val canBio = BiometricHelper.checkStrongBiometricAvailability(context) == BiometricAvailability.AVAILABLE
                        EmberCard(
                            shape = if (isExpressive) expressiveGroupShape(idx, totalItems) else null,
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

                    val hideIdx = curIdx++
                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(hideIdx, totalItems) else null,
                        contentPadding = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Hide balances",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Mask amounts across screens in public",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                            }
                            Switch(
                                checked = prefs.hideBalances,
                                onCheckedChange = viewModel::setHideBalances
                            )
                        }
                    }

                    val secIdx = curIdx
                    EmberCard(
                        shape = if (isExpressive) expressiveGroupShape(secIdx, totalItems) else null,
                        contentPadding = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Block screenshots & Recents",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Hides financial data in Android app switcher",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textMuted
                                )
                            }
                            Switch(
                                checked = prefs.flagSecureEnabled,
                                onCheckedChange = viewModel::setFlagSecure
                            )
                        }
                    }
                }
            }

            item(key = "offline_note") {
                EmberCard(contentPadding = 16.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "100% offline · private by default",
                            fontFamily = InterFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Database is encrypted at rest with SQLCipher AES-256 and a Keystore-wrapped key. Cloud auto-backup is disabled and backups exclude your PIN hash.",
                            fontFamily = InterFont,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            item(key = "reset") {
                EmberCard(
                    accentBorderColor = if (isExpressive) null else colors.expense.copy(alpha = 0.45f),
                    containerColor = if (isExpressive) colors.expense.copy(alpha = 0.1f) else null,
                    onClick = { onRequireAuth { confirmReset = true } },
                    contentPadding = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EmberIcon(kind = EmberIconKind.TRASH, tint = colors.expense, size = 20.dp)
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
                        text = "EMBER v${BuildConfig.VERSION_NAME}",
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
                                EmberIcon(kind = EmberIconKind.CHECK, tint = if (isExpressive) colors.onPrimaryContainer else colors.primary, size = 18.dp)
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

    if (showEditBudget) {
        AlertDialog(
            onDismissRequest = { showEditBudget = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Monthly spending budget", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EmberTextField(
                        value = budgetInput,
                        onValueChange = {
                            budgetInput = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }
                            budgetError = null
                        },
                        label = "Monthly limit (0 or blank to disable)",
                        placeholder = "15,000",
                        prefix = prefs.selectedCurrency.symbol,
                        error = budgetError,
                        keyboardType = KeyboardType.Decimal
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0L, 5000L, 15000L, 30000L).forEach { v ->
                            TextButton(onClick = { budgetInput = if (v == 0L) "" else v.toString(); budgetError = null }) {
                                Text(
                                    text = if (v == 0L) "Off" else MoneyFormatter.format(v * 100L, prefs.selectedCurrency),
                                    color = colors.primary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updateMonthlyBudget(
                            input = budgetInput,
                            onError = { budgetError = it },
                            onSuccess = { showEditBudget = false }
                        )
                    }
                ) { Text("Save", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showEditBudget = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (showEditDisplayName) {
        AlertDialog(
            onDismissRequest = { showEditDisplayName = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Your QR name", color = colors.textPrimary) },
            text = {
                EmberTextField(
                    value = displayNameInput,
                    onValueChange = { if (it.length <= 40) displayNameInput = it },
                    label = "Name shown to friends",
                    placeholder = "Your name"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.setDisplayName(displayNameInput)
                        showEditDisplayName = false
                    }
                ) { Text("Save", color = colors.primary) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDisplayName = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (showPinSetup) {
        val canBio = BiometricHelper.checkStrongBiometricAvailability(context) == BiometricAvailability.AVAILABLE
        AlertDialog(
            onDismissRequest = { showPinSetup = false },
            containerColor = colors.surfaceElevated,
            title = { Text("Set separate Ember PIN", color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EmberTextField(
                        value = pinFirst,
                        onValueChange = { if (it.length <= 6) { pinFirst = it.filter(Char::isDigit); pinError = null } },
                        label = "New PIN (4–6 digits)",
                        placeholder = "••••",
                        keyboardType = KeyboardType.NumberPassword,
                        isPassword = true
                    )
                    EmberTextField(
                        value = pinConfirm,
                        onValueChange = { if (it.length <= 6) { pinConfirm = it.filter(Char::isDigit); pinError = null } },
                        label = "Confirm PIN",
                        placeholder = "••••",
                        error = pinError,
                        keyboardType = KeyboardType.NumberPassword,
                        isPassword = true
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
                        "• ${payload.recurringRules.size} recurring rules\n" +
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
                EmberTextField(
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
                    "All transactions, people, IOUs, recurring rules, and settings will be permanently deleted from this device.",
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

private fun applyLockMode(
    mode: AppLockMode,
    context: android.content.Context,
    activity: FragmentActivity?,
    viewModel: SettingsViewModel,
    onSuppressAutoLock: () -> Unit,
    onOpenPinSetup: () -> Unit
) {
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
        AppLockMode.CUSTOM_PIN -> onOpenPinSetup()
    }
}

@Composable
private fun LauncherIconTile(
    option: AppLauncherIcon,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = Ember.colors
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(if (selected) colors.primaryContainer.copy(alpha = 0.72f) else colors.surfaceElevated)
            .border(BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) colors.primary else colors.border), shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LauncherIconSwatch(option = option, modifier = Modifier.size(38.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = option.title,
                fontFamily = InterFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = option.launcherLabel,
                fontFamily = JetBrainsMonoFont,
                fontSize = 10.sp,
                color = if (selected) colors.primary else colors.textMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LauncherIconSwatch(
    option: AppLauncherIcon,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                when (option) {
                    AppLauncherIcon.VAULT_PRISM -> Color(0xFF08131A)
                    AppLauncherIcon.TERMINAL_CLASSIC -> Color(0xFF070B0E)
                    AppLauncherIcon.EMBER_BOT -> Color(0xFF141413)
                    AppLauncherIcon.EMERALD_SAFE -> Color(0xFF0B2219)
                    AppLauncherIcon.COBALT_LEDGER -> Color(0xFF162556)
                    AppLauncherIcon.STEALTH_CALC -> Color(0xFF18191C)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        when (option) {
            AppLauncherIcon.EMBER_BOT -> {
                EmberBotMascot(size = 24.dp, bodyColor = Color(0xFFD97757), eyeColor = Color(0xFFF4F1EA))
            }
            AppLauncherIcon.VAULT_PRISM -> {
                Canvas(Modifier.size(24.dp)) {
                    val w = size.width; val h = size.height
                    val p = Path().apply {
                        moveTo(w * 0.5f, h * 0.08f); lineTo(w * 0.92f, h * 0.5f)
                        lineTo(w * 0.5f, h * 0.92f); lineTo(w * 0.08f, h * 0.5f); close()
                    }
                    drawPath(p, Color(0xFF163542))
                    drawRect(Color(0xFFC8FF00), Offset(w * 0.28f, h * 0.26f), Size(w * 0.14f, h * 0.48f))
                    drawRect(Color(0xFF24D4FF), Offset(w * 0.42f, h * 0.26f), Size(w * 0.32f, h * 0.12f))
                    drawRect(Color(0xFFC8FF00), Offset(w * 0.42f, h * 0.44f), Size(w * 0.24f, h * 0.12f))
                    drawRect(Color(0xFF24D4FF), Offset(w * 0.42f, h * 0.62f), Size(w * 0.32f, h * 0.12f))
                    drawRect(Color(0xFFFFB020), Offset(w * 0.44f, h * 0.12f), Size(w * 0.12f, h * 0.08f))
                }
            }
            AppLauncherIcon.TERMINAL_CLASSIC -> {
                Canvas(Modifier.size(24.dp)) {
                    val w = size.width; val h = size.height
                    drawRect(Color(0xFF24D4FF), Offset(0f, h * 0.35f), Size(w * 0.20f, h * 0.10f))
                    drawRect(Color(0xFFC8FF00), Offset(w * 0.28f, h * 0.20f), Size(w * 0.15f, h * 0.60f))
                    drawRect(Color(0xFFC8FF00), Offset(w * 0.43f, h * 0.20f), Size(w * 0.36f, h * 0.13f))
                    drawRect(Color(0xFFC8FF00), Offset(w * 0.43f, h * 0.44f), Size(w * 0.28f, h * 0.12f))
                    drawRect(Color(0xFFC8FF00), Offset(w * 0.43f, h * 0.67f), Size(w * 0.36f, h * 0.13f))
                    drawRect(Color(0xFF24D4FF), Offset(w * 0.68f, h * 0.20f), Size(w * 0.12f, h * 0.13f))
                }
            }
            AppLauncherIcon.EMERALD_SAFE -> {
                Canvas(Modifier.size(22.dp)) {
                    drawCircle(Color(0xFF34D399), size.minDimension * 0.38f, style = Stroke(3.5f))
                    drawCircle(Color(0xFFA7F3D0), size.minDimension * 0.14f)
                }
            }
            AppLauncherIcon.COBALT_LEDGER -> {
                Canvas(Modifier.size(22.dp)) {
                    val w = size.width; val h = size.height
                    drawRect(Color(0xFFE0ECFF), Offset(w * 0.15f, h * 0.2f), Size(w * 0.7f, h * 0.14f))
                    drawRect(Color(0xFF60A5FA), Offset(w * 0.15f, h * 0.44f), Size(w * 0.5f, h * 0.14f))
                    drawRect(Color(0xFF93C5FD), Offset(w * 0.15f, h * 0.68f), Size(w * 0.6f, h * 0.14f))
                }
            }
            AppLauncherIcon.STEALTH_CALC -> {
                Canvas(Modifier.size(22.dp)) {
                    val w = size.width; val h = size.height
                    drawRect(Color(0xFFE4E6EB), Offset(w * 0.24f, h * 0.14f), Size(w * 0.09f, h * 0.28f))
                    drawRect(Color(0xFFE4E6EB), Offset(w * 0.14f, h * 0.24f), Size(w * 0.28f, h * 0.09f))
                    drawRect(Color(0xFF9AA0A6), Offset(w * 0.58f, h * 0.24f), Size(w * 0.28f, h * 0.09f))
                    drawRect(Color(0xFF9AA0A6), Offset(w * 0.14f, h * 0.66f), Size(w * 0.28f, h * 0.09f))
                    drawRect(Color(0xFFF59E0B), Offset(w * 0.58f, h * 0.60f), Size(w * 0.28f, h * 0.08f))
                    drawRect(Color(0xFFF59E0B), Offset(w * 0.58f, h * 0.73f), Size(w * 0.28f, h * 0.08f))
                }
            }
        }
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
    val preview = themeSpecFor(option, context = context, darkTheme = !Ember.spec.isLightAppearance)
    val colors = Ember.colors
    val cardShape = shape ?: RoundedCornerShape(Ember.spec.cardRadius)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (selected && Ember.spec.isExpressive) colors.primaryContainer.copy(alpha = 0.72f) else colors.surface)
            .then(
                if (!Ember.spec.isExpressive) {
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
            if (option == AppTheme.EMBER_CLI) {
                EmberBotMascot(
                    size = 24.dp,
                    bodyColor = preview.colors.primary,
                    eyeColor = preview.colors.textPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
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
                        .background(preview.colors.surfaceElevated)
                )
            }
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
                EmberStatusBadge(label = option.badge, color = if (selected) colors.primary else colors.textMuted)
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
            EmberIcon(kind = EmberIconKind.CHECK, tint = colors.primary, size = 18.dp)
        }
    }
}
