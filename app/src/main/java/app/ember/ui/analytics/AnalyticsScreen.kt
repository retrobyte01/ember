package app.ember.ui.analytics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.core.money.MoneyFormatter
import app.ember.domain.model.CategoryId
import app.ember.domain.model.CategorySpend
import app.ember.domain.model.MonthTrendPoint
import app.ember.domain.model.TransactionType
import app.ember.ui.components.AmountText
import app.ember.ui.components.EmptyState
import app.ember.ui.components.EmberCard
import app.ember.ui.components.EmberChip
import app.ember.ui.components.EmberStatusBadge
import app.ember.ui.components.EmberTopBar
import app.ember.ui.components.SectionDivider
import app.ember.ui.components.TopBarIconAction
import app.ember.ui.icons.EmberIcon
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.icons.categoryAccentColor
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember
import app.ember.ui.theme.expressiveGroupShape
import java.time.YearMonth
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onAddTransaction: () -> Unit,
    onExportPdf: (YearMonth) -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val colors = Ember.colors
    val currency = Ember.currency
    val hidden = Ember.hideBalances
    val data = state.analytics
    val isExpenseView = state.activeType == TransactionType.EXPENSE
    val breakdown = if (isExpenseView) data.spendingByCategory else data.incomeByCategory
    var showBudgetsSheet by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        EmberTopBar(
            titleContent = {
                Text(
                    text = "Analytics",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = colors.textPrimary
                )
            },
            actions = {
                TopBarIconAction(
                    icon = EmberIconKind.WALLET,
                    contentDescription = "Manage category budgets",
                    tint = if (state.categoryBudgets.isNotEmpty()) colors.primary else colors.textPrimary,
                    onClick = { showBudgetsSheet = true }
                )
                TopBarIconAction(
                    icon = EmberIconKind.ARROW_UP,
                    contentDescription = "Export PDF statement",
                    tint = colors.secondary,
                    onClick = { onExportPdf(state.selectedMonth) }
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "month_picker") {
                EmberCard(contentPadding = 10.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = viewModel::previousMonth),
                            contentAlignment = Alignment.Center
                        ) {
                            EmberIcon(kind = EmberIconKind.CHEVRON_LEFT, tint = colors.textPrimary, size = 18.dp)
                        }
                        Text(
                            text = state.monthLabel,
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.2.sp,
                            color = colors.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .alpha(if (state.canGoNext) 1f else 0.25f)
                                .clickable(enabled = state.canGoNext, onClick = viewModel::nextMonth),
                            contentAlignment = Alignment.Center
                        ) {
                            EmberIcon(kind = EmberIconKind.CHEVRON_RIGHT, tint = colors.textPrimary, size = 18.dp)
                        }
                    }
                }
            }

            if (data.transactionCount == 0) {
                item(key = "empty") {
                    EmptyState(
                        icon = EmberIconKind.STATS,
                        title = "No data for this month",
                        subtitle = "Add income or expenses to see your breakdown, trend, and net change.",
                        actionLabel = "Add transaction",
                        onAction = onAddTransaction
                    )
                }
            } else {
                item(key = "summary") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnalyticsStatCard(
                            label = "INCOME",
                            amountPaise = data.totalIncomePaise,
                            color = colors.income,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsStatCard(
                            label = "EXPENSES",
                            amountPaise = data.totalExpensePaise,
                            color = colors.expense,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item(key = "net") {
                    val momDelta = if (state.prevMonthExpensePaise > 0L) {
                        ((data.totalExpensePaise - state.prevMonthExpensePaise).toDouble() /
                            state.prevMonthExpensePaise.toDouble() * 100.0).roundToInt()
                    } else null

                    EmberCard(contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "NET CHANGE",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = colors.textMuted
                                )
                                Spacer(Modifier.height(4.dp))
                                AmountText(
                                    amountPaise = data.netChangePaise,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (data.netChangePaise >= 0L) colors.income else colors.expense,
                                    includePlus = data.netChangePaise > 0L,
                                    spacedSign = true
                                )
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (momDelta != null) {
                                    val up = momDelta > 0
                                    val arrow = if (up) "↑" else "↓"
                                    EmberStatusBadge(
                                        label = "$arrow ${abs(momDelta)}% vs prev mo",
                                        color = if (up) colors.expense else colors.income
                                    )
                                }
                                Text(
                                    text = "${data.transactionCount} tx",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }

                // Quick spending velocity insights
                item(key = "insights") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EmberCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                            Column {
                                Text(
                                    text = "DAILY AVG SPEND",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.8.sp,
                                    color = colors.textMuted
                                )
                                Spacer(Modifier.height(4.dp))
                                AmountText(
                                    amountPaise = state.avgDailyExpensePaise,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                            }
                        }
                        EmberCard(modifier = Modifier.weight(1f), contentPadding = 14.dp) {
                            val top = state.largestExpense
                            Column {
                                Text(
                                    text = "LARGEST EXPENSE",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.8.sp,
                                    color = colors.textMuted
                                )
                                Spacer(Modifier.height(4.dp))
                                if (top != null) {
                                    Text(
                                        text = if (hidden) "${currency.symbol} ••••" else MoneyFormatter.format(top.amountPaise, currency),
                                        fontFamily = InterFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = colors.expense,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = top.note.ifBlank { top.category.label },
                                        fontSize = 11.sp,
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Text(
                                        text = "None",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "type_toggle") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EmberChip(
                            label = "Spending",
                            selected = isExpenseView,
                            accentColor = colors.expense,
                            onClick = { viewModel.setActiveType(TransactionType.EXPENSE) },
                            modifier = Modifier.weight(1f)
                        )
                        EmberChip(
                            label = "Income",
                            selected = !isExpenseView,
                            accentColor = colors.income,
                            onClick = { viewModel.setActiveType(TransactionType.INCOME) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (state.dailyTotalsPaise.any { it > 0L }) {
                    item(key = "daily_chart") {
                        EmberCard(contentPadding = 16.dp) {
                            Column {
                                Text(
                                    text = if (isExpenseView) "DAILY SPENDING" else "DAILY INCOME",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = colors.textMuted
                                )
                                Spacer(Modifier.height(14.dp))
                                DailyBarChart(
                                    dailyTotals = state.dailyTotalsPaise,
                                    barColor = if (isExpenseView) colors.expense else colors.income,
                                    trackColor = colors.surfaceElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(84.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("1", fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = colors.textMuted)
                                    Text("${state.dailyTotalsPaise.size / 2}", fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = colors.textMuted)
                                    Text("${state.dailyTotalsPaise.size}", fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = colors.textMuted)
                                }
                            }
                        }
                    }
                }

                if (state.sixMonthTrend.any { it.incomePaise > 0L || it.expensePaise > 0L }) {
                    item(key = "six_month_trend") {
                        EmberCard(contentPadding = 16.dp) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "6-MONTH CASHFLOW",
                                        fontFamily = JetBrainsMonoFont,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.sp,
                                        color = colors.textMuted
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        TrendLegendDot("Income", colors.income)
                                        TrendLegendDot("Spent", colors.expense)
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                SixMonthTrendChart(
                                    points = state.sixMonthTrend,
                                    incomeColor = colors.income,
                                    expenseColor = colors.expense,
                                    trackColor = colors.surfaceElevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(86.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    state.sixMonthTrend.forEach { pt ->
                                        Text(
                                            text = pt.shortLabel,
                                            fontFamily = JetBrainsMonoFont,
                                            fontSize = 9.5.sp,
                                            color = colors.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (breakdown.isNotEmpty()) {
                    item(key = "spend_divider") {
                        SectionDivider(label = if (isExpenseView) "SPENDING BY CATEGORY" else "INCOME BY CATEGORY")
                    }

                    item(key = "donut") {
                        EmberCard(contentPadding = 20.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                SpendingRingChart(
                                    items = breakdown,
                                    modifier = Modifier.size(124.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    breakdown.take(4).forEach { cat ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(categoryAccentColor(cat.category))
                                                )
                                                Text(
                                                    text = cat.category.label,
                                                    fontFamily = InterFont,
                                                    fontSize = 13.sp,
                                                    color = colors.textPrimary
                                                )
                                            }
                                            Text(
                                                text = "${cat.percentage.roundToInt()}%",
                                                fontFamily = JetBrainsMonoFont,
                                                fontSize = 11.sp,
                                                color = colors.textSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    itemsIndexed(
                        items = breakdown,
                        key = { _, it -> "cat_${state.activeType.id}_${it.category.id}" }
                    ) { idx, cat ->
                        CategoryBreakdownRow(
                            item = cat,
                            budgetLimitPaise = if (isExpenseView) state.categoryBudgets[cat.category] ?: 0L else 0L,
                            onTapBudget = if (isExpenseView) ({ showBudgetsSheet = true }) else null,
                            shape = if (Ember.spec.isExpressive) expressiveGroupShape(idx, breakdown.size) else null
                        )
                    }
                }
            }
        }
    }

    if (showBudgetsSheet) {
        val spentMap = data.spendingByCategory.associate { it.category to it.amountPaise }
        CategoryBudgetsSheet(
            budgets = state.categoryBudgets,
            spentByCategory = spentMap,
            onSetBudget = viewModel::setCategoryBudget,
            onDismiss = { showBudgetsSheet = false }
        )
    }
}

@Composable
private fun TrendLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(
            text = label,
            fontFamily = JetBrainsMonoFont,
            fontSize = 9.5.sp,
            color = Ember.colors.textSecondary
        )
    }
}

@Composable
private fun SixMonthTrendChart(
    points: List<MonthTrendPoint>,
    incomeColor: Color,
    expenseColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = points.maxOfOrNull { maxOf(it.incomePaise, it.expensePaise) }?.coerceAtLeast(1L) ?: 1L
    Canvas(modifier = modifier) {
        val count = points.size.coerceAtLeast(1)
        val groupW = size.width / count
        val barW = (groupW * 0.28f).coerceAtLeast(6f)
        val pairGap = (barW * 0.3f).coerceAtLeast(2f)

        for (i in 0 until count) {
            val pt = points[i]
            val groupCenter = i * groupW + groupW / 2f
            val leftX = groupCenter - barW - pairGap / 2f
            val rightX = groupCenter + pairGap / 2f

            drawRoundRect(
                color = trackColor,
                topLeft = Offset(leftX, size.height - 4f),
                size = Size(barW, 4f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(rightX, size.height - 4f),
                size = Size(barW, 4f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            if (pt.incomePaise > 0L) {
                val frac = (pt.incomePaise.toDouble() / maxVal.toDouble()).toFloat().coerceIn(0f, 1f)
                val h = (size.height * frac).coerceAtLeast(8f)
                drawRoundRect(
                    color = incomeColor,
                    topLeft = Offset(leftX, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
            if (pt.expensePaise > 0L) {
                val frac = (pt.expensePaise.toDouble() / maxVal.toDouble()).toFloat().coerceIn(0f, 1f)
                val h = (size.height * frac).coerceAtLeast(8f)
                drawRoundRect(
                    color = expenseColor,
                    topLeft = Offset(rightX, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

@Composable
private fun DailyBarChart(
    dailyTotals: List<Long>,
    barColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = dailyTotals.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    Canvas(modifier = modifier) {
        val count = dailyTotals.size.coerceAtLeast(1)
        val slotW = size.width / count
        val barW = (slotW * 0.56f).coerceAtLeast(3f)
        val gap = (slotW - barW) / 2f

        for (i in 0 until count) {
            val value = dailyTotals[i]
            val frac = (value.toDouble() / maxVal.toDouble()).toFloat().coerceIn(0f, 1f)
            val x = i * slotW + gap
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(x, size.height - 4f),
                size = Size(barW, 4f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            if (value > 0L) {
                val h = (size.height * frac).coerceAtLeast(8f)
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(x, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
    }
}

@Composable
private fun AnalyticsStatCard(
    label: String,
    amountPaise: Long,
    color: Color,
    modifier: Modifier = Modifier
) {
    EmberCard(modifier = modifier, contentPadding = 14.dp) {
        Column {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFont,
                fontSize = 10.sp,
                letterSpacing = 0.9.sp,
                color = Ember.colors.textMuted
            )
            Spacer(Modifier.height(6.dp))
            AmountText(
                amountPaise = amountPaise,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun SpendingRingChart(
    items: List<CategorySpend>,
    modifier: Modifier = Modifier
) {
    val track = Ember.colors.surfaceElevated
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = size.minDimension * 0.14f
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )
            var start = -90f
            val gap = if (items.size > 1) 4f else 0f
            items.forEach { cat ->
                val sweep = (cat.percentage / 100f * 360f - gap).coerceAtLeast(1.5f)
                drawArc(
                    color = categoryAccentColor(cat.category),
                    startAngle = start + gap / 2f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                start += cat.percentage / 100f * 360f
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${items.size}",
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Ember.colors.textPrimary
            )
            Text(
                text = "CATS",
                fontFamily = JetBrainsMonoFont,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                color = Ember.colors.textMuted
            )
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    item: CategorySpend,
    budgetLimitPaise: Long = 0L,
    onTapBudget: (() -> Unit)? = null,
    shape: Shape? = null
) {
    val colors = Ember.colors
    val currency = Ember.currency
    val hidden = Ember.hideBalances
    val accent = categoryAccentColor(item.category)
    val animatedFraction by animateFloatAsState(
        targetValue = (item.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(420),
        label = "catBar"
    )
    val hasLimit = budgetLimitPaise > 0L
    val overLimit = hasLimit && item.amountPaise > budgetLimitPaise

    EmberCard(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        accentBorderColor = if (!Ember.spec.isExpressive && overLimit) colors.expense.copy(alpha = 0.55f) else null,
        onClick = onTapBudget,
        contentPadding = 14.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(accent)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = item.category.label,
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${item.percentage.roundToInt()}%",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 11.sp,
                        color = colors.textMuted
                    )
                }
                Text(
                    text = if (hidden) "${currency.symbol} ••••" else MoneyFormatter.format(item.amountPaise, currency),
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (overLimit) colors.expense else colors.textPrimary
                )
            }
            if (hasLimit) {
                val capPct = ((item.amountPaise.toDouble() / budgetLimitPaise.toDouble()) * 100.0).roundToInt()
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (hidden) "Cap: ${currency.symbol} ••••" else "Cap: ${MoneyFormatter.format(budgetLimitPaise, currency)}",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp,
                        color = colors.textMuted
                    )
                    Text(
                        text = if (overLimit) "OVER ($capPct%)" else "$capPct% used",
                        fontFamily = JetBrainsMonoFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = when {
                            overLimit -> colors.expense
                            capPct >= 80 -> colors.warning
                            else -> colors.income
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surfaceElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animatedFraction)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (overLimit) colors.expense else accent)
                )
            }
        }
    }
}
