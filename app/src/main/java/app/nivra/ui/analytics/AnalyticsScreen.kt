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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.core.money.MoneyFormatter
import app.nivra.domain.model.CategorySpend
import app.nivra.ui.components.AmountText
import app.nivra.ui.components.EmptyState
import app.nivra.ui.components.NivraCard
import app.nivra.ui.components.NivraTopBar
import app.nivra.ui.components.SectionDivider
import app.nivra.ui.icons.NivraIcon
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.icons.categoryAccentColor
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.expressiveGroupShape
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onAddTransaction: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val colors = Nivra.colors
    val data = state.analytics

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
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = if (Nivra.spec.useGlassBackdrop) 156.dp else 108.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Month Selector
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
                // Summary Strip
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
                            Text(
                                text = "${data.transactionCount} tx",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }

                if (data.spendingByCategory.isNotEmpty()) {
                    item(key = "spend_divider") {
                        SectionDivider(label = "SPENDING BY CATEGORY")
                    }

                    // Tasteful minimalist ring chart
                    item(key = "donut") {
                        NivraCard(contentPadding = 20.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                SpendingRingChart(
                                    items = data.spendingByCategory,
                                    modifier = Modifier.size(124.dp)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    data.spendingByCategory.take(4).forEach { cat ->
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
                        items = data.spendingByCategory,
                        key = { _, it -> "cat_${it.category.id}" }
                    ) { idx, cat ->
                        CategoryBreakdownRow(
                            item = cat,
                            shape = if (Nivra.spec.isExpressive) expressiveGroupShape(idx, data.spendingByCategory.size) else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsStatCard(
    label: String,
    amountPaise: Long,
    color: androidx.compose.ui.graphics.Color,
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
    shape: androidx.compose.ui.graphics.Shape? = null
) {
    val colors = Nivra.colors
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
                    text = MoneyFormatter.format(item.amountPaise, Nivra.currency),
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
