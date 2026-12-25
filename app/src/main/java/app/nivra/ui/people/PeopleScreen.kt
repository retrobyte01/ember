package app.nivra.ui.people

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.core.date.DateUtils
import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.IouDirection
import app.nivra.domain.model.IouStatus
import app.nivra.domain.model.IouWithDetails
import app.nivra.ui.components.AmountText
import app.nivra.ui.components.EmptyState
import app.nivra.ui.components.NivraCard
import app.nivra.ui.components.NivraChip
import app.nivra.ui.components.NivraStatusBadge
import app.nivra.ui.components.NivraTextField
import app.nivra.ui.components.NivraTopBar
import app.nivra.ui.components.SectionDivider
import app.nivra.ui.components.TopBarIconAction
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.expressiveGroupShape

@Composable
fun PeopleScreen(
    viewModel: PeopleViewModel,
    onAddIou: (IouDirection) -> Unit,
    onSelectIou: (IouWithDetails) -> Unit,
    onScanQr: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val colors = Nivra.colors
    var searchOpen by remember { mutableStateOf(false) }

    val showTheyOwe = state.filter == PeopleFilter.ALL || state.filter == PeopleFilter.THEY_OWE_ME
    val showIOwe = state.filter == PeopleFilter.ALL || state.filter == PeopleFilter.I_OWE_THEM
    val showPaid = state.filter == PeopleFilter.PAID

    val hasAnyVisible = (showTheyOwe && state.theyOweList.isNotEmpty()) ||
        (showIOwe && state.iOweList.isNotEmpty()) ||
        (showPaid && state.paidList.isNotEmpty())

    Column(modifier = Modifier.fillMaxSize()) {
        NivraTopBar(
            titleContent = {
                Column {
                    Text(
                        text = "People",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "SEPARATE FROM AVAILABLE BALANCE",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = colors.textMuted
                    )
                }
            },
            actions = {
                TopBarIconAction(
                    icon = NivraIconKind.SEARCH,
                    contentDescription = "Search IOUs",
                    tint = if (searchOpen || state.searchQuery.isNotBlank()) colors.primary else colors.textPrimary,
                    onClick = {
                        searchOpen = !searchOpen
                        if (!searchOpen) viewModel.setSearchQuery("")
                    }
                )
                TopBarIconAction(
                    icon = NivraIconKind.QR,
                    contentDescription = "Scan Nivra QR code",
                    tint = colors.primary,
                    onClick = onScanQr
                )
            }
        )

        AnimatedVisibility(visible = searchOpen) {
            NivraTextField(
                value = state.searchQuery,
                onValueChange = viewModel::setSearchQuery,
                label = "Search",
                placeholder = "Person, reason, or note...",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // Summary header row
        val currency = Nivra.currency
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NivraCard(
                modifier = Modifier.weight(1f),
                containerColor = if (Nivra.spec.isExpressive) colors.secondaryContainer else null,
                contentPadding = 14.dp
            ) {
                Column {
                    Text(
                        text = if (Nivra.spec.isExpressive) "They owe you" else "THEY OWE YOU",
                        fontFamily = if (Nivra.spec.isExpressive) InterFont else JetBrainsMonoFont,
                        fontSize = 10.sp,
                        letterSpacing = if (Nivra.spec.isExpressive) 0.2.sp else 0.8.sp,
                        color = if (Nivra.spec.isExpressive) colors.onSecondaryContainer.copy(alpha = 0.78f) else colors.textMuted
                    )
                    Spacer(Modifier.height(6.dp))
                    AmountText(
                        amountPaise = state.totalOwedToMePaise,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (Nivra.spec.isExpressive) colors.onSecondaryContainer else colors.owedToMe
                    )
                }
            }
            NivraCard(
                modifier = Modifier.weight(1f),
                containerColor = if (Nivra.spec.isExpressive) colors.tertiaryContainer else null,
                contentPadding = 14.dp
            ) {
                Column {
                    Text(
                        text = if (Nivra.spec.isExpressive) "You owe" else "YOU OWE",
                        fontFamily = if (Nivra.spec.isExpressive) InterFont else JetBrainsMonoFont,
                        fontSize = 10.sp,
                        letterSpacing = if (Nivra.spec.isExpressive) 0.2.sp else 0.8.sp,
                        color = if (Nivra.spec.isExpressive) colors.onTertiaryContainer.copy(alpha = 0.78f) else colors.textMuted
                    )
                    Spacer(Modifier.height(6.dp))
                    AmountText(
                        amountPaise = state.totalIOwePaise,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (Nivra.spec.isExpressive) colors.onTertiaryContainer else colors.iOwe
                    )
                }
            }
        }

        // Filter + Sort chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PeopleFilter.entries.forEach { f ->
                NivraChip(
                    label = f.label,
                    selected = state.filter == f,
                    onClick = { viewModel.setFilter(f) }
                )
            }
            if (state.filter != PeopleFilter.PAID) {
                NivraChip(
                    label = "Sort: ${state.sort.label}",
                    selected = false,
                    accentColor = colors.secondary,
                    onClick = viewModel::cycleSort
                )
            }
        }

        if (!hasAnyVisible) {
            val isSearching = state.searchQuery.isNotBlank()
            EmptyState(
                icon = NivraIconKind.PEOPLE,
                title = when {
                    isSearching -> "No matching IOUs"
                    state.filter == PeopleFilter.PAID -> "No settled IOUs yet"
                    state.filter == PeopleFilter.THEY_OWE_ME -> "Nobody owes you right now"
                    state.filter == PeopleFilter.I_OWE_THEM -> "You owe nobody right now"
                    else -> "No IOUs tracked yet"
                },
                subtitle = if (isSearching) {
                    "Try a different name, reason, or filter."
                } else {
                    "Keep track of shared bills, lent money, due dates, and partial repayments."
                },
                actionLabel = if (isSearching) null else if (state.filter == PeopleFilter.I_OWE_THEM) "Record what you owe" else "Add an IOU",
                onAction = if (isSearching) null else ({
                    onAddIou(
                        if (state.filter == PeopleFilter.I_OWE_THEM) IouDirection.I_OWE_THEM
                        else IouDirection.THEY_OWE_ME
                    )
                }),
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(if (Nivra.spec.isExpressive) 3.dp else 12.dp)
            ) {
                if (showTheyOwe && state.theyOweList.isNotEmpty()) {
                    item(key = "hdr_they_owe") {
                        SectionDivider(label = "THEY OWE YOU")
                        if (Nivra.spec.isExpressive) Spacer(Modifier.height(4.dp))
                    }
                    itemsIndexed(items = state.theyOweList, key = { _, it -> "iou_${it.iou.id}" }) { idx, item ->
                        IouRowCard(
                            item = item,
                            shape = if (Nivra.spec.isExpressive) expressiveGroupShape(idx, state.theyOweList.size) else null,
                            onClick = { onSelectIou(item) }
                        )
                    }
                }
                if (showIOwe && state.iOweList.isNotEmpty()) {
                    item(key = "hdr_i_owe") {
                        Spacer(Modifier.height(if (Nivra.spec.isExpressive) 12.dp else 4.dp))
                        SectionDivider(label = "YOU OWE")
                        if (Nivra.spec.isExpressive) Spacer(Modifier.height(4.dp))
                    }
                    itemsIndexed(items = state.iOweList, key = { _, it -> "iou_${it.iou.id}" }) { idx, item ->
                        IouRowCard(
                            item = item,
                            shape = if (Nivra.spec.isExpressive) expressiveGroupShape(idx, state.iOweList.size) else null,
                            onClick = { onSelectIou(item) }
                        )
                    }
                }
                if (showPaid && state.paidList.isNotEmpty()) {
                    item(key = "hdr_paid") {
                        SectionDivider(label = "SETTLED")
                        if (Nivra.spec.isExpressive) Spacer(Modifier.height(4.dp))
                    }
                    itemsIndexed(items = state.paidList, key = { _, it -> "iou_${it.iou.id}" }) { idx, item ->
                        IouRowCard(
                            item = item,
                            shape = if (Nivra.spec.isExpressive) expressiveGroupShape(idx, state.paidList.size) else null,
                            onClick = { onSelectIou(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IouRowCard(
    item: IouWithDetails,
    onClick: () -> Unit,
    shape: androidx.compose.ui.graphics.Shape? = null
) {
    val colors = Nivra.colors
    val directionAccent = if (item.iou.direction == IouDirection.THEY_OWE_ME) colors.owedToMe else colors.iOwe
    val statusColor = iouStatusColor(item.status)
    val animatedProgress by animateFloatAsState(
        targetValue = item.progressFraction,
        animationSpec = tween(420),
        label = "iouProg"
    )

    NivraCard(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        accentBorderColor = if (!Nivra.spec.isExpressive && item.status == IouStatus.OVERDUE) colors.expense.copy(alpha = 0.55f) else null,
        onClick = onClick,
        contentPadding = 16.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.person.name,
                            fontFamily = InterFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = colors.textPrimary
                        )
                        NivraStatusBadge(label = item.status.label, color = statusColor)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.iou.reason,
                        fontFamily = InterFont,
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    AmountText(
                        amountPaise = if (item.status == IouStatus.PAID) item.iou.originalAmountPaise else item.remainingPaise,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.status == IouStatus.PAID) colors.textSecondary else directionAccent
                    )
                    if (item.paidPaise > 0L && item.status != IouStatus.PAID) {
                        Text(
                            text = "of ${MoneyFormatter.format(item.iou.originalAmountPaise, Nivra.currency)}",
                            fontFamily = if (Nivra.spec.isExpressive) InterFont else JetBrainsMonoFont,
                            fontSize = 10.sp,
                            color = colors.textMuted
                        )
                    }
                }
            }

            if (item.paidPaise > 0L || item.iou.dueEpochDay != null) {
                Spacer(Modifier.height(12.dp))
                if (item.paidPaise > 0L) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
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
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.iou.dueEpochDay?.let {
                            "Due ${DateUtils.formatShortDate(it)}"
                        } ?: "No due date",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 11.sp,
                        color = if (item.status == IouStatus.OVERDUE) colors.expense else colors.textMuted
                    )
                    if (item.paidPaise > 0L) {
                        Text(
                            text = "Paid ${MoneyFormatter.format(item.paidPaise, Nivra.currency)}",
                            fontFamily = if (Nivra.spec.isExpressive) InterFont else JetBrainsMonoFont,
                            fontSize = 11.sp,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun iouStatusColor(status: IouStatus): Color {
    val colors = Nivra.colors
    return when (status) {
        IouStatus.PENDING -> colors.secondary
        IouStatus.PARTIALLY_PAID -> colors.warning
        IouStatus.PAID -> colors.income
        IouStatus.OVERDUE -> colors.expense
    }
}
