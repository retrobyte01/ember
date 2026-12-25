package app.nivra.ui.transactions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.domain.model.CategoryId
import app.nivra.domain.model.Transaction
import app.nivra.ui.components.EmptyState
import app.nivra.ui.components.NivraChip
import app.nivra.ui.components.NivraTextField
import app.nivra.ui.components.NivraTopBar
import app.nivra.ui.components.SectionDivider
import app.nivra.ui.components.TopBarIconAction
import app.nivra.ui.dashboard.TransactionRowCard
import app.nivra.ui.icons.NivraIconKind
import app.nivra.ui.icons.categoryAccentColor
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra
import app.nivra.ui.theme.expressiveGroupShape

@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel,
    initialSearchOpen: Boolean = false,
    onAddTransaction: () -> Unit,
    onOpenRecurring: () -> Unit = {},
    onSelectTransaction: (Transaction) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val colors = Nivra.colors
    var searchOpen by remember(initialSearchOpen) { mutableStateOf(initialSearchOpen) }
    var showCategories by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        NivraTopBar(
            titleContent = {
                Column {
                    Text(
                        text = "History",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${state.totalCount} RECORDS · ${if (state.newestFirst) "NEWEST" else "OLDEST"}",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        color = colors.textMuted
                    )
                }
            },
            actions = {
                TopBarIconAction(
                    icon = NivraIconKind.REPEAT,
                    contentDescription = "Recurring transactions",
                    onClick = onOpenRecurring
                )
                TopBarIconAction(
                    icon = NivraIconKind.FILTER,
                    contentDescription = "Toggle category filter",
                    tint = if (showCategories || state.categoryFilter != null) colors.primary else colors.textPrimary,
                    onClick = { showCategories = !showCategories }
                )
                TopBarIconAction(
                    icon = NivraIconKind.SEARCH,
                    contentDescription = "Search",
                    tint = if (searchOpen || state.searchQuery.isNotBlank()) colors.primary else colors.textPrimary,
                    onClick = {
                        searchOpen = !searchOpen
                        if (!searchOpen) viewModel.setSearchQuery("")
                    }
                )
                TopBarIconAction(
                    icon = if (state.newestFirst) NivraIconKind.ARROW_DOWN else NivraIconKind.ARROW_UP,
                    contentDescription = "Sort by date",
                    onClick = viewModel::toggleSortOrder
                )
            }
        )

        AnimatedVisibility(visible = searchOpen) {
            NivraTextField(
                value = state.searchQuery,
                onValueChange = viewModel::setSearchQuery,
                label = "Search",
                placeholder = "Category, note or amount...",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // Filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TypeFilter.entries.forEach { filter ->
                NivraChip(
                    label = filter.label,
                    selected = state.typeFilter == filter,
                    onClick = { viewModel.setTypeFilter(filter) }
                )
            }
        }

        AnimatedVisibility(visible = showCategories) {
            val cats = when (state.typeFilter) {
                TypeFilter.EXPENSE -> CategoryId.expenseCategories
                TypeFilter.INCOME -> CategoryId.incomeCategories
                TypeFilter.ALL -> CategoryId.entries
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cats.forEach { cat ->
                    NivraChip(
                        label = cat.label,
                        selected = state.categoryFilter == cat,
                        accentColor = categoryAccentColor(cat),
                        leadingDotColor = categoryAccentColor(cat),
                        onClick = { viewModel.setCategoryFilter(cat) }
                    )
                }
            }
        }

        if (state.groups.isEmpty()) {
            EmptyState(
                icon = NivraIconKind.HISTORY,
                title = if (state.totalCount == 0) "No transactions yet" else "No matching records",
                subtitle = if (state.totalCount == 0) {
                    "Your income and expense timeline will appear here."
                } else {
                    "Try clearing your search or switching filters."
                },
                actionLabel = if (state.totalCount == 0) "Add transaction" else null,
                onAction = if (state.totalCount == 0) onAddTransaction else null,
                modifier = Modifier.weight(1f)
            )
        } else {
            val isExpressive = Nivra.spec.isExpressive
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(if (isExpressive) 3.dp else 10.dp)
            ) {
                state.groups.forEach { group ->
                    item(key = "hdr_${group.header}") {
                        Spacer(Modifier.height(if (isExpressive) 12.dp else 6.dp))
                        SectionDivider(label = group.header)
                        if (isExpressive) Spacer(Modifier.height(4.dp))
                    }
                    itemsIndexed(items = group.items, key = { _, it -> it.id }) { idx, tx ->
                        TransactionRowCard(
                            transaction = tx,
                            shape = if (isExpressive) expressiveGroupShape(idx, group.items.size) else null,
                            onClick = { onSelectTransaction(tx) }
                        )
                    }
                }
            }
        }
    }
}
