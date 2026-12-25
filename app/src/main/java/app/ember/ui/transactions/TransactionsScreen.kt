package app.ember.ui.transactions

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
import app.ember.domain.model.CategoryId
import app.ember.domain.model.Transaction
import app.ember.ui.components.EmptyState
import app.ember.ui.components.EmberChip
import app.ember.ui.components.EmberTextField
import app.ember.ui.components.EmberTopBar
import app.ember.ui.components.SectionDivider
import app.ember.ui.components.TopBarIconAction
import app.ember.ui.dashboard.TransactionRowCard
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.icons.categoryAccentColor
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember
import app.ember.ui.theme.expressiveGroupShape

@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel,
    initialSearchOpen: Boolean = false,
    onAddTransaction: () -> Unit,
    onOpenRecurring: () -> Unit = {},
    onSelectTransaction: (Transaction) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val colors = Ember.colors
    var searchOpen by remember(initialSearchOpen) { mutableStateOf(initialSearchOpen) }
    var showCategories by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        EmberTopBar(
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
                    icon = EmberIconKind.REPEAT,
                    contentDescription = "Recurring transactions",
                    onClick = onOpenRecurring
                )
                TopBarIconAction(
                    icon = EmberIconKind.FILTER,
                    contentDescription = "Toggle category filter",
                    tint = if (showCategories || state.categoryFilter != null) colors.primary else colors.textPrimary,
                    onClick = { showCategories = !showCategories }
                )
                TopBarIconAction(
                    icon = EmberIconKind.SEARCH,
                    contentDescription = "Search",
                    tint = if (searchOpen || state.searchQuery.isNotBlank()) colors.primary else colors.textPrimary,
                    onClick = {
                        searchOpen = !searchOpen
                        if (!searchOpen) viewModel.setSearchQuery("")
                    }
                )
                TopBarIconAction(
                    icon = if (state.newestFirst) EmberIconKind.ARROW_DOWN else EmberIconKind.ARROW_UP,
                    contentDescription = "Sort by date",
                    onClick = viewModel::toggleSortOrder
                )
            }
        )

        AnimatedVisibility(visible = searchOpen) {
            EmberTextField(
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
                EmberChip(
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
                    EmberChip(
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
                icon = EmberIconKind.HISTORY,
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
            val isExpressive = Ember.spec.isExpressive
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
