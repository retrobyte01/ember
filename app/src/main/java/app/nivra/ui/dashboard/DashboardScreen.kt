package app.nivra.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.core.date.DateUtils
import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.Transaction
import app.nivra.domain.model.TransactionType
import app.nivra.ui.components.AmountText
import app.nivra.ui.components.AnimatedAmountText
import app.nivra.ui.components.EmptyState
import app.nivra.ui.components.NivraCard
import app.nivra.ui.components.NivraChip
import app.nivra.ui.components.NivraSecondaryButton
import app.nivra.ui.components.NivraStatusBadge
import app.nivra.ui.components.NivraTopBar
import app.nivra.ui.components.SectionDivider
import app.nivra.ui.components.TopBarIconAction
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.icons.categoryAccentColor
import app.nivra.ui.icons.categoryTag
import app.nivra.ui.theme.ExpressiveCookieShape
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.expressiveGroupShape
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onAddTransaction: () -> Unit,
    onAddIncome: () -> Unit = {},
    onAddIou: () -> Unit,
    onScanQr: () -> Unit = {},
    onOpenTransactions: () -> Unit,
    onOpenRecurring: () -> Unit = {},
    onOpenPeople: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTransactionDetail: (Transaction) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val spec = Nivra.spec
    val colors = spec.colors
    val currency = Nivra.currency
    val summary = state.summary

    Column(modifier = Modifier.fillMaxSize()) {
        NivraTopBar(
            actions = {
                TopBarIconAction(
                    icon = if (state.hideBalances) NivraIconKind.EYE_OFF else NivraIconKind.EYE,
                    contentDescription = if (state.hideBalances) "Show amounts" else "Hide amounts",
                    tint = if (state.hideBalances) colors.primary else colors.textPrimary,
                    onClick = viewModel::toggleHideBalances
                )
                TopBarIconAction(
                    icon = NivraIconKind.SEARCH,
                    contentDescription = "Search transactions",
                    onClick = onOpenSearch
                )
                TopBarIconAction(
                    icon = NivraIconKind.STATS,
                    contentDescription = "Open analytics",
                    onClick = onOpenAnalytics
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = if (spec.isExpressive) 12.dp else 22.dp,
                bottom = 108.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (spec.isExpressive) 14.dp else 18.dp)
        ) {
            item(key = "hero") {
                if (spec.isExpressive) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(32.dp))
                            .background(colors.primaryContainer)
                            .padding(horizontal = 24.dp, vertical = 26.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 34.dp, y = (-30).dp)
                                .size(132.dp)
                                .clip(ExpressiveCookieShape(lobes = 8, depth = 0.1f))
                                .background(colors.primary.copy(alpha = 0.14f))
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = state.greeting.lowercase().replaceFirstChar { it.uppercase() },
                                fontFamily = InterFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = colors.onPrimaryContainer.copy(alpha = 0.78f)
                            )
                            Spacer(Modifier.height(6.dp))
                            AnimatedAmountText(
                                amountPaise = summary.availableBalancePaise,
                                fontSize = 46.sp,
                                color = colors.onPrimaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Available balance",
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = colors.onPrimaryContainer.copy(alpha = 0.76f)
                            )
                            AnimatedVisibility(
                                visible = summary.owedToMePaise > 0L || summary.iOwePaise > 0L,
                                enter = fadeIn() + slideInVertically()
                            ) {
                                Column {
                                    Spacer(Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(colors.onPrimaryContainer.copy(alpha = 0.1f))
                                            .clickable(onClick = onOpenPeople)
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Potential balance",
                                            fontFamily = InterFont,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = colors.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                        Text(
                                            text = if (state.hideBalances) "${currency.symbol} ••••" else MoneyFormatter.format(summary.potentialBalancePaise, currency),
                                            fontFamily = InterFont,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = colors.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (spec.isClaudeCode) "> ${state.greeting.lowercase()}" else state.greeting,
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            color = colors.textMuted
                        )
                        Spacer(Modifier.height(10.dp))
                        AnimatedAmountText(
                            amountPaise = summary.availableBalancePaise,
                            fontSize = 44.sp,
                            color = colors.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (spec.isClaudeCode) "available_balance" else "AVAILABLE BALANCE",
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            letterSpacing = 1.4.sp,
                            color = colors.primary
                        )

                        AnimatedVisibility(
                            visible = summary.owedToMePaise > 0L || summary.iOwePaise > 0L,
                            enter = fadeIn() + slideInVertically()
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Spacer(Modifier.height(14.dp))
                                val shape = RoundedCornerShape(999.dp)
                                Row(
                                    modifier = Modifier
                                        .clip(shape)
                                        .background(colors.surface)
                                        .border(BorderStroke(1.dp, colors.border), shape)
                                        .clickable(onClick = onOpenPeople)
                                        .padding(horizontal = 14.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "POTENTIAL",
                                        fontFamily = JetBrainsMonoFont,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp,
                                        color = colors.textMuted
                                    )
                                    Text(
                                        text = if (state.hideBalances) "${currency.symbol} ••••" else MoneyFormatter.format(summary.potentialBalancePaise, currency),
                                        fontFamily = InterFont,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = colors.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Action Pill Strip
            item(key = "quick_actions") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NivraChip(
                        label = "− Expense",
                        selected = false,
                        accentColor = colors.expense,
                        onClick = onAddTransaction
                    )
                    NivraChip(
                        label = "+ Income",
                        selected = false,
                        accentColor = colors.income,
                        onClick = onAddIncome
                    )
                    NivraChip(
                        label = "Scan QR",
                        selected = false,
                        accentColor = colors.primary,
                        onClick = onScanQr
                    )
                    NivraChip(
                        label = "Recurring",
                        selected = false,
                        accentColor = colors.secondary,
                        onClick = onOpenRecurring
                    )
                }
            }

            // Optional Monthly Budget Progress Card
            if (state.monthlyBudgetPaise > 0L) {
                item(key = "budget_card") {
                    val ratio = (summary.monthExpensePaise.toDouble() / state.monthlyBudgetPaise.toDouble()).toFloat()
                    val clamped = ratio.coerceIn(0f, 1f)
                    val animFrac by animateFloatAsState(targetValue = clamped, animationSpec = tween(450), label = "bgt")
                    val barColor = when {
                        ratio > 1f -> colors.expense
                        ratio >= 0.8f -> colors.warning
                        else -> colors.primary
                    }
                    val remaining = state.monthlyBudgetPaise - summary.monthExpensePaise
                    val dailyAllowance = (remaining / state.daysRemainingInMonth).coerceAtLeast(0L)

                    NivraCard(onClick = onOpenSettings, contentPadding = 14.dp) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Monthly budget",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = "${(ratio * 100).roundToInt()}%",
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = barColor
                                )
                            }
                            Spacer(Modifier.height(8.dp))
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
                                        .fillMaxWidth(animFrac)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(barColor)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val spentStr = if (state.hideBalances) "${currency.symbol} ••••"
                                else MoneyFormatter.format(summary.monthExpensePaise, currency)
                                val capStr = if (state.hideBalances) "${currency.symbol} ••••"
                                else MoneyFormatter.format(state.monthlyBudgetPaise, currency)
                                Text(
                                    text = "$spentStr of $capStr",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = when {
                                        state.hideBalances -> "••••/day"
                                        remaining < 0L -> "Over by ${MoneyFormatter.format(-remaining, currency)}"
                                        else -> "${MoneyFormatter.format(dailyAllowance, currency)}/day left"
                                    },
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = if (remaining < 0L) colors.expense else colors.textMuted
                                )
                            }
                        }
                    }
                }
            }

            item(key = "month_divider") {
                SectionDivider(label = state.monthLabel)
            }

            item(key = "month_cards") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (spec.isExpressive) 10.dp else 12.dp)
                ) {
                    MetricTile(
                        icon = NivraIconKind.ARROW_UP,
                        iconTint = if (spec.isExpressive) colors.onSecondaryContainer else colors.income,
                        label = "Income",
                        amountPaise = summary.monthIncomePaise,
                        amountColor = if (spec.isExpressive) colors.onSecondaryContainer else colors.income,
                        containerColor = if (spec.isExpressive) colors.secondaryContainer else null,
                        includePlus = true,
                        onClick = onOpenAnalytics,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        icon = NivraIconKind.ARROW_DOWN,
                        iconTint = if (spec.isExpressive) colors.onTertiaryContainer else colors.expense,
                        label = "Spent",
                        amountPaise = -summary.monthExpensePaise,
                        amountColor = if (spec.isExpressive) colors.onTertiaryContainer else if (summary.monthExpensePaise > 0L) colors.expense else colors.textPrimary,
                        containerColor = if (spec.isExpressive) colors.tertiaryContainer else null,
                        includePlus = false,
                        onClick = onOpenAnalytics,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (summary.monthIncomePaise > 0L) {
                item(key = "cashflow_ratio") {
                    val savedPaise = summary.monthIncomePaise - summary.monthExpensePaise
                    val savedPct = ((savedPaise.toDouble() / summary.monthIncomePaise.toDouble()) * 100.0).roundToInt()
                    val spendFraction = (summary.monthExpensePaise.toDouble() / summary.monthIncomePaise.toDouble())
                        .toFloat()
                        .coerceIn(0f, 1f)
                    val animSpend by animateFloatAsState(targetValue = spendFraction, animationSpec = tween(420), label = "cashflow")
                    NivraCard(onClick = onOpenAnalytics, contentPadding = 12.dp) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (spec.isClaudeCode) "savings_rate" else "CASHFLOW RATIO",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    color = colors.textMuted
                                )
                                Text(
                                    text = if (savedPct >= 0) "$savedPct% saved" else "Spent ${-savedPct + 100}% of income",
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (savedPct >= 0) colors.income else colors.expense
                                )
                            }
                            Spacer(Modifier.height(7.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.income.copy(alpha = 0.25f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(animSpend)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (savedPct < 0) colors.expense else colors.secondary)
                                )
                            }
                        }
                    }
                }
            }

            if (state.overBudgetCategoryCount > 0) {
                item(key = "cat_budget_alert") {
                    NivraCard(
                        accentBorderColor = if (spec.isExpressive) null else colors.warning.copy(alpha = 0.55f),
                        containerColor = if (spec.isExpressive) colors.warning.copy(alpha = 0.14f) else null,
                        contentPadding = 12.dp,
                        onClick = onOpenAnalytics
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NivraIcon(kind = NivraIconKind.ALERT, tint = colors.warning, size = 18.dp)
                            Text(
                                text = "${state.overBudgetCategoryCount} category budget${if (state.overBudgetCategoryCount > 1) "s" else ""} exceeded",
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            NivraStatusBadge(label = "CHECK", color = colors.warning)
                        }
                    }
                }
            }

            if (state.upcomingRecurring.isNotEmpty()) {
                val nextRule = state.upcomingRecurring.first()
                item(key = "upcoming_recurring") {
                    val isInc = nextRule.type == TransactionType.INCOME
                    val amountText = if (state.hideBalances) {
                        "${currency.symbol} ••••"
                    } else {
                        MoneyFormatter.format(nextRule.amountPaise, currency)
                    }
                    NivraCard(
                        contentPadding = 12.dp,
                        onClick = onOpenRecurring
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NivraIcon(kind = NivraIconKind.REPEAT, tint = colors.secondary, size = 18.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Upcoming: ${nextRule.category.label}" +
                                        if (nextRule.note.isNotBlank()) " · ${nextRule.note}" else "",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Due ${DateUtils.formatShortDate(nextRule.nextDueEpochDay)} · ${nextRule.frequency.label}",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 10.sp,
                                    color = colors.textMuted
                                )
                            }
                            Text(
                                text = (if (isInc) "+ " else "− ") + amountText,
                                fontFamily = InterFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isInc) colors.income else colors.expense
                            )
                        }
                    }
                }
            }

            item(key = "people_divider") {
                SectionDivider(label = "PEOPLE")
            }

            item(key = "people_cards") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (spec.isExpressive) 10.dp else 12.dp)
                    ) {
                        NivraCard(
                            modifier = Modifier.weight(1f),
                            onClick = onOpenPeople,
                            shape = if (spec.isExpressive) expressiveGroupShape(0, 2, outer = 24.dp, inner = 12.dp) else null,
                            contentPadding = 16.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (spec.isExpressive) Alignment.Start else Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(if (spec.isExpressive) ExpressiveCookieShape(lobes = 8) else RoundedCornerShape(10.dp))
                                        .background(colors.owedToMe.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    NivraIcon(kind = NivraIconKind.ARROW_UP_RIGHT, tint = colors.owedToMe, size = 20.dp)
                                }
                                Spacer(Modifier.height(10.dp))
                                AmountText(
                                    amountPaise = summary.owedToMePaise,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Owed to you",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                        NivraCard(
                            modifier = Modifier.weight(1f),
                            onClick = onOpenPeople,
                            shape = if (spec.isExpressive) expressiveGroupShape(1, 2, outer = 24.dp, inner = 12.dp) else null,
                            contentPadding = 16.dp
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (spec.isExpressive) Alignment.Start else Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(if (spec.isExpressive) ExpressiveCookieShape(lobes = 8) else RoundedCornerShape(10.dp))
                                        .background(colors.iOwe.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    NivraIcon(kind = NivraIconKind.ARROW_DOWN_LEFT, tint = colors.iOwe, size = 20.dp)
                                }
                                Spacer(Modifier.height(10.dp))
                                AmountText(
                                    amountPaise = summary.iOwePaise,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "You owe",
                                    fontFamily = InterFont,
                                    fontSize = 12.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    if (summary.overdueCount > 0) {
                        NivraCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentBorderColor = if (spec.isExpressive) null else colors.expense.copy(alpha = 0.55f),
                            containerColor = if (spec.isExpressive) colors.expense.copy(alpha = 0.12f) else null,
                            contentPadding = 12.dp,
                            onClick = onOpenPeople
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NivraIcon(kind = NivraIconKind.ALERT, tint = colors.expense, size = 18.dp)
                                Text(
                                    text = "${summary.overdueCount} overdue IOU${if (summary.overdueCount > 1) "s" else ""} need attention",
                                    fontFamily = InterFont,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                NivraStatusBadge(label = "VIEW", color = colors.expense)
                            }
                        }
                    }
                }
            }

            item(key = "recent_divider") {
                SectionDivider(label = "RECENT")
            }

            if (state.recentTransactions.isEmpty()) {
                item(key = "empty_recent") {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        EmptyState(
                            icon = NivraIconKind.HISTORY,
                            title = "No activity yet",
                            subtitle = "Record your first income or expense, or track who owes you money.",
                            actionLabel = "Add transaction",
                            onAction = onAddTransaction
                        )
                        NivraSecondaryButton(
                            text = "Add an IOU",
                            icon = NivraIconKind.PEOPLE,
                            tint = colors.primary,
                            onClick = onAddIou
                        )
                    }
                }
            } else {
                if (spec.isExpressive) {
                    item(key = "expressive_recent_group") {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            val count = state.recentTransactions.size
                            state.recentTransactions.forEachIndexed { idx, tx ->
                                TransactionRowCard(
                                    transaction = tx,
                                    shape = expressiveGroupShape(idx, count),
                                    onClick = { onOpenTransactionDetail(tx) }
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = state.recentTransactions,
                        key = { _, it -> it.id }
                    ) { _, tx ->
                        TransactionRowCard(
                            transaction = tx,
                            onClick = { onOpenTransactionDetail(tx) }
                        )
                    }
                }

                item(key = "see_all") {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        NivraSecondaryButton(
                            text = "View all history",
                            icon = NivraIconKind.CHEVRON_RIGHT,
                            tint = colors.primary,
                            onClick = onOpenTransactions
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: NivraIconKind,
    iconTint: Color,
    label: String,
    amountPaise: Long,
    amountColor: Color,
    containerColor: Color?,
    includePlus: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = Nivra.spec
    val colors = spec.colors
    NivraCard(
        modifier = modifier,
        containerColor = containerColor,
        onClick = onClick,
        contentPadding = if (spec.isExpressive) 16.dp else 14.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (spec.isExpressive) 34.dp else 28.dp)
                        .clip(if (spec.isExpressive) ExpressiveCookieShape(lobes = 8) else RoundedCornerShape(8.dp))
                        .background(iconTint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    NivraIcon(kind = icon, tint = iconTint, size = 16.dp)
                }
                Text(
                    text = label,
                    fontFamily = InterFont,
                    fontWeight = if (spec.isExpressive) FontWeight.SemiBold else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = if (containerColor != null) amountColor.copy(alpha = 0.85f) else colors.textSecondary
                )
            }
            Spacer(Modifier.height(14.dp))
            AmountText(
                amountPaise = if (amountPaise == 0L) 0L else amountPaise,
                fontSize = if (spec.isExpressive) 21.sp else 19.sp,
                fontWeight = FontWeight.Bold,
                color = if (containerColor != null) amountColor else if (amountPaise == 0L) colors.textPrimary else amountColor,
                includePlus = includePlus,
                spacedSign = true
            )
        }
    }
}

@Composable
fun TransactionRowCard(
    transaction: Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape? = null
) {
    val spec = Nivra.spec
    val colors = spec.colors
    val isIncome = transaction.type == TransactionType.INCOME
    val accent = categoryAccentColor(transaction.category)
    val signedPaise = if (isIncome) transaction.amountPaise else -transaction.amountPaise

    NivraCard(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        contentPadding = 14.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(if (spec.isExpressive) ExpressiveCookieShape(lobes = 8) else RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .then(
                        if (!spec.isExpressive) {
                            Modifier.border(BorderStroke(1.dp, accent.copy(alpha = 0.30f)), RoundedCornerShape(11.dp))
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = categoryTag(transaction.category),
                    fontFamily = if (spec.isExpressive) InterFont else JetBrainsMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = accent
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.category.label,
                    fontFamily = InterFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = colors.textPrimary
                )
                Spacer(Modifier.height(2.dp))
                val meta = buildString {
                    if (transaction.note.isNotBlank()) {
                        append(transaction.note)
                        append(" · ")
                    }
                    append(DateUtils.formatTime(transaction.timestampMillis))
                }
                Text(
                    text = meta,
                    fontFamily = InterFont,
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(10.dp))
            AmountText(
                amountPaise = signedPaise,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (isIncome) colors.income else colors.expense,
                includePlus = isIncome,
                spacedSign = true
            )
        }
    }
}
