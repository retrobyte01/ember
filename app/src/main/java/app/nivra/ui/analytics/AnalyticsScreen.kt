package app.nivra.ui.analytics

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.CategorySpend
import app.nivra.domain.model.TransactionType
import app.nivra.ui.components.AmountText
import app.nivra.ui.components.EmptyState
import app.nivra.ui.components.NivraCard
import app.nivra.ui.components.NivraChip
import app.nivra.ui.components.NivraStatusBadge
import app.nivra.ui.components.NivraTopBar
import app.nivra.ui.components.SectionDivider
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.icons.categoryAccentColor
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.expressiveGroupShape
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onAddTransaction: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val colors = Nivra.colors
    val data = state.analytics
    val isExpenseView = state.activeType == TransactionType.EXPENSE
    val breakdown = if (isExpenseView) data.spendingByCategory else data.incomeByCategory

    Column(modifier = Modifier.fillMaxSize()) {
        NivraTopBar(
            titleContent = {
                Text(
                    text = "Analytics",
                    fontFamily = InterFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = colors.textPrimary
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "month_picker") {
                NivraCard(contentPadding = 10.dp) {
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
                            NivraIcon(kind = NivraIconKind.CHEVRON_LEFT, tint = colors.textPrimary, size = 18.dp)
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
                            NivraIcon(kind = NivraIconKind.CHEVRON_RIGHT, tint = colors.textPrimary, size = 18.dp)
                        }
                    }
                }
            }

            if (data.transactionCount == 0) {
                item(key = "empty") {
                    EmptyState(
                        icon = NivraIconKind.STATS,
                        title = "No data for this month",
                        subtitle = "Add income or expenses to see your breakdown and net change.",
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

                    NivraCard(contentPadding = 16.dp) {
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
                                    NivraStatusBadge(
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

                item(key = "type_toggle") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NivraChip(
                            label = "Spending",
                            selected = isExpenseView,
                            accentColor = colors.expense,
                            onClick = { viewModel.setActiveType(TransactionType.EXPENSE) },
                            modifier = Modifier.weight(1f)
                        )
                        NivraChip(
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
                        NivraCard(contentPadding = 16.dp) {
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

                if (breakdown.isNotEmpty()) {
                    item(key = "spend_divider") {
                        SectionDivider(label = if (isExpenseView) "SPENDING BY CATEGORY" else "INCOME BY CATEGORY")
                    }

                    item(key = "donut") {
                        NivraCard(contentPadding = 20.dp) {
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
                            shape = if (Nivra.spec.isExpressive) expressiveGroupShape(idx, breakdown.size) else null
                        )
                    }
                }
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
    NivraCard(modifier = modifier, contentPadding = 14.dp) {
        Column {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFont,
                fontSize = 10.sp,
                letterSpacing = 0.9.sp,
                color = Nivra.colors.textMuted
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
    val track = Nivra.colors.surfaceElevated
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
                color = Nivra.colors.textPrimary
            )
            Text(
                text = "CATS",
                fontFamily = JetBrainsMonoFont,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                color = Nivra.colors.textMuted
            )
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    item: CategorySpend,
    shape: Shape? = null
) {
    val colors = Nivra.colors
    val currency = Nivra.currency
    val hidden = Nivra.hideBalances
    val accent = categoryAccentColor(item.category)
    val animatedFraction by animateFloatAsState(
        targetValue = (item.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(420),
        label = "catBar"
    )

    NivraCard(modifier = Modifier.fillMaxWidth(), shape = shape, contentPadding = 14.dp) {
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
                    color = colors.textPrimary
                )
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
                        .background(accent)
                )
            }
        }
    }
}
