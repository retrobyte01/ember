package app.nivra.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.nivra.AppContainer
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import app.nivra.ui.analytics.AnalyticsScreen
import app.nivra.ui.analytics.AnalyticsViewModel
import app.nivra.ui.components.NavBarItem
import app.nivra.ui.components.NivraBackdrop
import app.nivra.ui.components.NivraBottomBar
import app.nivra.ui.components.NivraFab
import app.nivra.ui.components.QuickAddSheet
import app.nivra.ui.dashboard.DashboardScreen
import app.nivra.ui.dashboard.DashboardViewModel
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.people.AddIouSheet
import app.nivra.ui.people.IouDetailSheet
import app.nivra.ui.people.PendingQrAction
import app.nivra.ui.people.PeopleScreen
import app.nivra.ui.people.PeopleViewModel
import app.nivra.ui.people.QrConfirmSheet
import app.nivra.ui.people.QrScannerDialog
import app.nivra.ui.people.QrShareMode
import app.nivra.ui.people.QrShareSheet
import app.nivra.ui.settings.SettingsScreen
import app.nivra.ui.settings.SettingsViewModel
import app.nivra.ui.theme.Nivra
import dev.chrisbanes.haze.hazeSource
import app.nivra.ui.transactions.AddEditTransactionSheet
import app.nivra.ui.transactions.TransactionDetailSheet
import app.nivra.ui.transactions.TransactionsScreen
import app.nivra.ui.transactions.TransactionsViewModel

@Composable
fun NivraMainShell(
    container: AppContainer,
    onSuppressAutoLock: () -> Unit = {}
) {
    val dashboardVm: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(
            container.preferencesRepository,
            container.transactionRepository,
            container.iouRepository,
            container.calculateBalance
        )
    )
    val transactionsVm: TransactionsViewModel = viewModel(
        factory = TransactionsViewModel.Factory(
            container.transactionRepository,
            container.validateInputs
        )
    )
    val peopleVm: PeopleViewModel = viewModel(
        factory = PeopleViewModel.Factory(
            container.iouRepository,
            container.validateInputs
        )
    )
    val analyticsVm: AnalyticsViewModel = viewModel(
        factory = AnalyticsViewModel.Factory(
            container.transactionRepository,
            container.calculateAnalytics
        )
    )
    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            container.preferencesRepository,
            container.transactionRepository,
            container.iouRepository,
            container.backupManager,
            container.validateInputs
        )
    )

    val peopleState by peopleVm.uiState.collectAsState()

    var currentRoute by remember { mutableStateOf(Routes.HOME) }
    var openSearchOnTransactions by remember { mutableStateOf(false) }

    var showQuickAdd by remember { mutableStateOf(false) }
    var txSheetType by remember { mutableStateOf<TransactionType?>(null) }
    var editingTx by remember { mutableStateOf<Transaction?>(null) }
    var detailTx by remember { mutableStateOf<Transaction?>(null) }
    var addIouDirection by remember { mutableStateOf<IouDirection?>(null) }
    var detailIouId by remember { mutableStateOf<Long?>(null) }
    var qrShareMode by remember { mutableStateOf<QrShareMode?>(null) }
    var showQrScanner by remember { mutableStateOf(false) }
    var pendingQrAction by remember { mutableStateOf<PendingQrAction?>(null) }

    val navItems = remember {
        listOf(
            NavBarItem(Routes.HOME, "Home", NivraIconKind.HOME),
            NavBarItem(Routes.TRANSACTIONS, "History", NivraIconKind.HISTORY),
            NavBarItem(Routes.PEOPLE, "People", NivraIconKind.PEOPLE),
            NavBarItem(Routes.ANALYTICS, "Stats", NivraIconKind.STATS),
            NavBarItem(Routes.SETTINGS, "Settings", NivraIconKind.SETTINGS)
        )
    }

    val activeDetailIou = detailIouId?.let { id ->
        (peopleState.theyOweList + peopleState.iOweList + peopleState.paidList)
            .firstOrNull { it.iou.id == id }
    }

    val hazeState = Nivra.hazeState
    val isGlass = Nivra.spec.useFloatingGlassBar

    if (isGlass) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Put BOTH bokeh backdrop AND scrollable content inside hazeSource
            // so the floating Liquid Glass capsule bar blurs both colors & cards live!
            NivraBackdrop(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (hazeState != null) Modifier.hazeSource(state = hazeState) else Modifier)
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
                            onAddIou = { addIouDirection = IouDirection.THEY_OWE_ME },
                            onOpenTransactions = { openSearchOnTransactions = false; currentRoute = Routes.TRANSACTIONS },
                            onOpenPeople = { currentRoute = Routes.PEOPLE },
                            onOpenAnalytics = { currentRoute = Routes.ANALYTICS },
                            onOpenSearch = { openSearchOnTransactions = true; currentRoute = Routes.TRANSACTIONS },
                            onOpenTransactionDetail = { detailTx = it }
                        )
                        Routes.TRANSACTIONS -> TransactionsScreen(
                            viewModel = transactionsVm,
                            initialSearchOpen = openSearchOnTransactions,
                            onAddTransaction = { editingTx = null; txSheetType = TransactionType.EXPENSE },
                            onSelectTransaction = { detailTx = it }
                        )
                        Routes.PEOPLE -> PeopleScreen(
                            viewModel = peopleVm,
                            onAddIou = { dir -> addIouDirection = dir },
                            onSelectIou = { item -> detailIouId = item.iou.id },
                            onScanQr = { showQrScanner = true }
                        )
                        Routes.ANALYTICS -> AnalyticsScreen(
                            viewModel = analyticsVm,
                            onAddTransaction = { editingTx = null; txSheetType = TransactionType.EXPENSE }
                        )
                        Routes.SETTINGS -> SettingsScreen(
                            viewModel = settingsVm,
                            onSuppressAutoLock = onSuppressAutoLock
                        )
                    }
                }
            }

            if (currentRoute != Routes.SETTINGS) {
                NivraFab(
                    onClick = { showQuickAdd = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 112.dp)
                )
            }

            NivraBottomBar(
                items = navItems,
                selectedRoute = currentRoute,
                onSelect = {
                    if (it != Routes.TRANSACTIONS) openSearchOnTransactions = false
                    currentRoute = it
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    } else {
        NivraBackdrop {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    NivraBottomBar(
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
                                onAddIou = { addIouDirection = IouDirection.THEY_OWE_ME },
                                onOpenTransactions = { openSearchOnTransactions = false; currentRoute = Routes.TRANSACTIONS },
                                onOpenPeople = { currentRoute = Routes.PEOPLE },
                                onOpenAnalytics = { currentRoute = Routes.ANALYTICS },
                                onOpenSearch = { openSearchOnTransactions = true; currentRoute = Routes.TRANSACTIONS },
                                onOpenTransactionDetail = { detailTx = it }
                            )
                            Routes.TRANSACTIONS -> TransactionsScreen(
                                viewModel = transactionsVm,
                                initialSearchOpen = openSearchOnTransactions,
                                onAddTransaction = { editingTx = null; txSheetType = TransactionType.EXPENSE },
                                onSelectTransaction = { detailTx = it }
                            )
                            Routes.PEOPLE -> PeopleScreen(
                                viewModel = peopleVm,
                                onAddIou = { dir -> addIouDirection = dir },
                                onSelectIou = { item -> detailIouId = item.iou.id },
                                onScanQr = { showQrScanner = true }
                            )
                            Routes.ANALYTICS -> AnalyticsScreen(
                                viewModel = analyticsVm,
                                onAddTransaction = { editingTx = null; txSheetType = TransactionType.EXPENSE }
                            )
                            Routes.SETTINGS -> SettingsScreen(
                                viewModel = settingsVm,
                                onSuppressAutoLock = onSuppressAutoLock
                            )
                        }
                    }

                    if (currentRoute != Routes.SETTINGS) {
                        NivraFab(
                            onClick = { showQuickAdd = true },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 18.dp, bottom = 16.dp)
                        )
                    }
                }
            }
        }
    }

    if (showQuickAdd) {
        QuickAddSheet(
            onDismiss = { showQuickAdd = false },
            onAddIncome = { editingTx = null; txSheetType = TransactionType.INCOME },
            onAddExpense = { editingTx = null; txSheetType = TransactionType.EXPENSE },
            onTheyOweMe = { addIouDirection = IouDirection.THEY_OWE_ME },
            onIOweThem = { addIouDirection = IouDirection.I_OWE_THEM }
        )
    }

    val openTxType = txSheetType
    if (openTxType != null) {
        AddEditTransactionSheet(
            initialType = openTxType,
            existing = editingTx,
            onDismiss = { txSheetType = null; editingTx = null },
            onSave = { existingId, type, amountInput, category, timestampMillis, note, onError, onSuccess ->
                transactionsVm.saveTransaction(
                    existingId = existingId,
                    type = type,
                    amountInput = amountInput,
                    category = category,
                    timestampMillis = timestampMillis,
                    note = note,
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
            onDelete = {
                transactionsVm.deleteTransaction(selectedTx.id) { detailTx = null }
            }
        )
    }

    val openIouDir = addIouDirection
    if (openIouDir != null) {
        AddIouSheet(
            initialDirection = openIouDir,
            knownPeople = peopleState.knownPeople,
            onDismiss = { addIouDirection = null },
            onCreate = { personName, direction, amountInput, reason, createdDay, dueDay, note, onError, onSuccess ->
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
        )
    }

    if (activeDetailIou != null) {
        IouDetailSheet(
            item = activeDetailIou,
            onDismiss = { detailIouId = null; qrShareMode = null },
            onRecordPayment = { amountInput, note, onError, onSuccess ->
                peopleVm.recordPayment(
                    iou = activeDetailIou,
                    amountInput = amountInput,
                    note = note,
                    onError = onError,
                    onSuccess = onSuccess
                )
            },
            onShareQr = { mode -> qrShareMode = mode },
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
            ensureRef = { peopleVm.ensureExternalRef(activeDetailIou.iou.id) },
            onDismiss = { qrShareMode = null }
        )
    }

    if (showQrScanner) {
        QrScannerDialog(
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

    val qrAction = pendingQrAction
    if (qrAction != null) {
        QrConfirmSheet(
            action = qrAction,
            onDismiss = { pendingQrAction = null },
            onConfirmNewIou = { payload, name ->
                peopleVm.applyQrNewIou(payload, name) { pendingQrAction = null }
            },
            onConfirmPayment = { payload, matched ->
                peopleVm.applyQrPayment(payload, matched) { pendingQrAction = null }
            }
        )
    }
}
