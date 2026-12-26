package app.ember.ui.navigation

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.ember.AppContainer
import app.ember.domain.model.IouDirection
import app.ember.domain.model.IouWithDetails
import app.ember.domain.model.Transaction
import app.ember.domain.model.TransactionType
import app.ember.ui.analytics.AnalyticsScreen
import app.ember.ui.analytics.AnalyticsViewModel
import app.ember.ui.components.NavBarItem
import app.ember.ui.components.EmberBackdrop
import app.ember.ui.components.EmberBottomBar
import app.ember.ui.components.EmberFab
import app.ember.ui.components.QuickAddSheet
import app.ember.ui.dashboard.DashboardScreen
import app.ember.ui.dashboard.DashboardViewModel
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.people.AddIouSheet
import app.ember.ui.people.IouDetailSheet
import app.ember.ui.people.PendingQrAction
import app.ember.ui.people.PeopleScreen
import app.ember.ui.people.PeopleViewModel
import app.ember.ui.people.QrConfirmSheet
import app.ember.ui.people.QrScannerOverlay
import app.ember.ui.people.QrShareMode
import app.ember.ui.people.QrShareSheet
import app.ember.ui.settings.SettingsScreen
import app.ember.ui.settings.SettingsViewModel
import app.ember.ui.transactions.AddEditTransactionSheet
import app.ember.ui.transactions.RecurringRulesSheet
import app.ember.ui.transactions.TransactionDetailSheet
import app.ember.ui.transactions.TransactionsScreen
import app.ember.ui.transactions.TransactionsViewModel
import kotlinx.coroutines.launch
import java.time.YearMonth

@Composable
fun EmberMainShell(
    container: AppContainer,
    onSuppressAutoLock: () -> Unit = {},
    onRequireAuth: (onAuthorized: () -> Unit) -> Unit = { it() }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val dashboardVm: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(
            container.preferencesRepository,
            container.transactionRepository,
            container.iouRepository,
            container.recurringRepository,
            container.budgetRepository,
            container.calculateBalance,
            container.clockTick
        )
    )
    val transactionsVm: TransactionsViewModel = viewModel(
        factory = TransactionsViewModel.Factory(
            container.transactionRepository,
            container.recurringRepository,
            container.validateInputs,
            container.clockTick
        )
    )
    val peopleVm: PeopleViewModel = viewModel(
        factory = PeopleViewModel.Factory(
            container.iouRepository,
            container.transactionRepository,
            container.preferencesRepository,
            container.validateInputs
        )
    )
    val analyticsVm: AnalyticsViewModel = viewModel(
        factory = AnalyticsViewModel.Factory(
            container.transactionRepository,
            container.budgetRepository,
            container.calculateAnalytics,
            container.validateInputs,
            container.clockTick
        )
    )
    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            container.preferencesRepository,
            container.transactionRepository,
            container.iouRepository,
            container.recurringRepository,
            container.budgetRepository,
            container.backupManager,
            container.validateInputs
        )
    )

    val peopleState by peopleVm.uiState.collectAsState()
    val recurringRules by transactionsVm.recurringRules.collectAsState()

    var currentRoute by remember { mutableStateOf(Routes.HOME) }
    var openSearchOnTransactions by remember { mutableStateOf(false) }

    var showQuickAdd by remember { mutableStateOf(false) }
    var txSheetType by remember { mutableStateOf<TransactionType?>(null) }
    var editingTx by remember { mutableStateOf<Transaction?>(null) }
    var detailTx by remember { mutableStateOf<Transaction?>(null) }
    var showRecurringSheet by remember { mutableStateOf(false) }
    var addIouDirection by remember { mutableStateOf<IouDirection?>(null) }
    var editingIou by remember { mutableStateOf<IouWithDetails?>(null) }
    var detailIouId by remember { mutableStateOf<Long?>(null) }
    var qrShareMode by remember { mutableStateOf<QrShareMode?>(null) }
    var showQrScanner by remember { mutableStateOf(false) }
    var pendingQrAction by remember { mutableStateOf<PendingQrAction?>(null) }
    var pendingPdfMonth by remember { mutableStateOf<YearMonth?>(null) }

    val pdfExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val month = pendingPdfMonth
        pendingPdfMonth = null
        if (uri != null && month != null) {
            scope.launch {
                val res = container.backupManager.exportPdfStatementToUri(uri, month)
                val msg = if (res.isSuccess) {
                    "PDF statement saved (${res.getOrThrow()} transactions)."
                } else {
                    res.exceptionOrNull()?.message ?: "Could not save PDF statement."
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        container.refreshClock()
    }

    val navItems = remember {
        listOf(
            NavBarItem(Routes.HOME, "Home", EmberIconKind.HOME),
            NavBarItem(Routes.TRANSACTIONS, "History", EmberIconKind.HISTORY),
            NavBarItem(Routes.PEOPLE, "People", EmberIconKind.PEOPLE),
            NavBarItem(Routes.ANALYTICS, "Stats", EmberIconKind.STATS),
            NavBarItem(Routes.SETTINGS, "Settings", EmberIconKind.SETTINGS)
        )
    }

    val activeDetailIou = detailIouId?.let { id ->
        (peopleState.theyOweList + peopleState.iOweList + peopleState.paidList)
            .firstOrNull { it.iou.id == id }
    }

    EmberBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    EmberBottomBar(
                        items = navItems,
                        selectedRoute = currentRoute,
                        onSelect = {
                            if (it != Routes.TRANSACTIONS) openSearchOnTransactions = false
                            currentRoute = it
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                ) {
                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        },
                        label = "tabTransition"
                    ) { route ->
                        when (route) {
                            Routes.HOME -> DashboardScreen(
                                viewModel = dashboardVm,
                                onAddTransaction = { editingTx = null; txSheetType = TransactionType.EXPENSE },
                                onAddIncome = { editingTx = null; txSheetType = TransactionType.INCOME },
                                onAddIou = { editingIou = null; addIouDirection = IouDirection.THEY_OWE_ME },
                                onScanQr = { showQrScanner = true },
                                onOpenTransactions = { openSearchOnTransactions = false; currentRoute = Routes.TRANSACTIONS },
                                onOpenRecurring = { showRecurringSheet = true },
                                onOpenPeople = { currentRoute = Routes.PEOPLE },
                                onOpenAnalytics = { currentRoute = Routes.ANALYTICS },
                                onOpenSearch = { openSearchOnTransactions = true; currentRoute = Routes.TRANSACTIONS },
                                onOpenSettings = { currentRoute = Routes.SETTINGS },
                                onOpenTransactionDetail = { detailTx = it }
                            )
                            Routes.TRANSACTIONS -> TransactionsScreen(
                                viewModel = transactionsVm,
                                initialSearchOpen = openSearchOnTransactions,
                                onAddTransaction = { editingTx = null; txSheetType = TransactionType.EXPENSE },
                                onOpenRecurring = { showRecurringSheet = true },
                                onSelectTransaction = { detailTx = it }
                            )
                            Routes.PEOPLE -> PeopleScreen(
                                viewModel = peopleVm,
                                onAddIou = { dir -> editingIou = null; addIouDirection = dir },
                                onSelectIou = { item -> detailIouId = item.iou.id },
                                onScanQr = { showQrScanner = true }
                            )
                            Routes.ANALYTICS -> AnalyticsScreen(
                                viewModel = analyticsVm,
                                onAddTransaction = { editingTx = null; txSheetType = TransactionType.EXPENSE },
                                onExportPdf = { month ->
                                    onRequireAuth {
                                        pendingPdfMonth = month
                                        onSuppressAutoLock()
                                        pdfExportLauncher.launch("ember-statement-$month.pdf")
                                    }
                                }
                            )
                            Routes.SETTINGS -> SettingsScreen(
                                viewModel = settingsVm,
                                onSuppressAutoLock = onSuppressAutoLock,
                                onRequireAuth = onRequireAuth
                            )
                        }
                    }

                    if (currentRoute != Routes.SETTINGS) {
                        EmberFab(
                            onClick = { showQuickAdd = true },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 18.dp, bottom = 16.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showQrScanner,
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(140))
            ) {
                QrScannerOverlay(
                    onSuppressAutoLock = onSuppressAutoLock,
                    onDismiss = { showQrScanner = false },
                    onResult = { raw ->
                        showQrScanner = false
                        peopleVm.processScannedQr(raw) { action ->
                            pendingQrAction = action
                        }
                    }
                )
            }
        }
    }

    if (showQuickAdd) {
        QuickAddSheet(
            onDismiss = { showQuickAdd = false },
            onAddIncome = { editingTx = null; txSheetType = TransactionType.INCOME },
            onAddExpense = { editingTx = null; txSheetType = TransactionType.EXPENSE },
            onTheyOweMe = { editingIou = null; addIouDirection = IouDirection.THEY_OWE_ME },
            onIOweThem = { editingIou = null; addIouDirection = IouDirection.I_OWE_THEM }
        )
    }

    val openTxType = txSheetType
    if (openTxType != null) {
        AddEditTransactionSheet(
            initialType = openTxType,
            existing = editingTx,
            onDismiss = { txSheetType = null; editingTx = null },
            onSave = { existingId, type, amountInput, category, timestampMillis, note, recurringFreq, onError, onSuccess ->
                transactionsVm.saveTransaction(
                    existingId = existingId,
                    type = type,
                    amountInput = amountInput,
                    category = category,
                    timestampMillis = timestampMillis,
                    note = note,
                    recurringFrequency = recurringFreq,
                    onError = onError,
                    onSuccess = onSuccess
                )
            }
        )
    }

    val selectedTx = detailTx
    if (selectedTx != null) {
        TransactionDetailSheet(
            transaction = selectedTx,
            onDismiss = { detailTx = null },
            onEdit = {
                editingTx = selectedTx
                txSheetType = selectedTx.type
                detailTx = null
            },
            onDuplicateToday = {
                transactionsVm.duplicateToday(selectedTx) { detailTx = null }
            },
            onDelete = {
                transactionsVm.deleteTransaction(selectedTx.id) { detailTx = null }
            }
        )
    }

    if (showRecurringSheet) {
        RecurringRulesSheet(
            rules = recurringRules,
            onAddRule = transactionsVm::addRecurringRule,
            onRunDueNow = transactionsVm::runDueRecurringNow,
            onToggleActive = transactionsVm::toggleRecurringRule,
            onDelete = transactionsVm::deleteRecurringRule,
            onDismiss = { showRecurringSheet = false }
        )
    }

    val openIouDir = addIouDirection
    if (openIouDir != null) {
        AddIouSheet(
            initialDirection = openIouDir,
            knownPeople = peopleState.knownPeople,
            existing = editingIou,
            onDismiss = { addIouDirection = null; editingIou = null },
            onSave = { existing, personName, direction, amountInput, reason, createdDay, dueDay, note, onError, onSuccess ->
                if (existing != null) {
                    peopleVm.updateIou(
                        iou = existing,
                        personName = personName,
                        direction = direction,
                        amountInput = amountInput,
                        reason = reason,
                        createdEpochDay = createdDay,
                        dueEpochDay = dueDay,
                        note = note,
                        onError = onError,
                        onSuccess = onSuccess
                    )
                } else {
                    peopleVm.createIou(
                        personName = personName,
                        direction = direction,
                        amountInput = amountInput,
                        reason = reason,
                        createdEpochDay = createdDay,
                        dueEpochDay = dueDay,
                        note = note,
                        onError = onError,
                        onSuccess = onSuccess
                    )
                }
            }
        )
    }

    if (activeDetailIou != null) {
        IouDetailSheet(
            item = activeDetailIou,
            onDismiss = { detailIouId = null; qrShareMode = null },
            onRecordPayment = { amountInput, note, alsoRecordTx, onError, onSuccess ->
                peopleVm.recordPayment(
                    iou = activeDetailIou,
                    amountInput = amountInput,
                    note = note,
                    alsoRecordTransaction = alsoRecordTx,
                    onError = onError,
                    onSuccess = onSuccess
                )
            },
            onShareQr = { mode -> qrShareMode = mode },
            onEditIou = {
                editingIou = activeDetailIou
                addIouDirection = activeDetailIou.iou.direction
                detailIouId = null
            },
            onSuppressAutoLock = onSuppressAutoLock,
            onDeletePayment = { paymentId ->
                peopleVm.deletePayment(paymentId)
            },
            onDeleteIou = {
                peopleVm.deleteIou(activeDetailIou.iou.id) { detailIouId = null }
            }
        )
    }

    val activeQrShare = qrShareMode
    if (activeDetailIou != null && activeQrShare != null) {
        QrShareSheet(
            item = activeDetailIou,
            initialMode = activeQrShare,
            savedDisplayName = peopleState.displayName,
            onSaveDisplayName = peopleVm::updateDisplayName,
            ensureRef = { peopleVm.ensureExternalRef(activeDetailIou.iou.id) },
            onDismiss = { qrShareMode = null }
        )
    }

    val qrAction = pendingQrAction
    if (qrAction != null) {
        QrConfirmSheet(
            action = qrAction,
            onDismiss = { pendingQrAction = null },
            onConfirmNewIou = { payload, name ->
                peopleVm.applyQrNewIou(payload, name) { pendingQrAction = null }
            },
            onConfirmPayment = { payload, matched, alsoRecordTx ->
                peopleVm.applyQrPayment(payload, matched, alsoRecordTx) { pendingQrAction = null }
            }
        )
    }
}
