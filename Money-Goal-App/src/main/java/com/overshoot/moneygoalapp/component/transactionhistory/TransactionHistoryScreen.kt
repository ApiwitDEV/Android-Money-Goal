package com.overshoot.moneygoalapp.component.transactionhistory

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.overshoot.moneygoalapp.component.home.uistatemodel.TransactionUIState
import com.overshoot.moneygoalapp.component.transactionhistory.stateholder.viewmodel.TransactionHistoryViewModel
import com.overshoot.moneygoalapp.theme.CategoryBills
import com.overshoot.moneygoalapp.theme.CategoryFood
import com.overshoot.moneygoalapp.theme.CategoryShopping
import com.overshoot.moneygoalapp.theme.CategoryTransport
import com.overshoot.moneygoalapp.theme.PrimaryPurple
import org.koin.androidx.compose.koinViewModel

private val QUICK_FILTERS = listOf(
    "This Week", "This Month", "Food", "Transport", "Bills", "Shopping", "Over \$20"
)

private val NL_SUGGESTIONS = listOf(
    "Transport costs over \$50",
    "All food purchases last week",
    "Bills this month",
    "Shopping over \$100"
)

private data class SearchFilter(
    val category: String? = null,
    val timeWindow: String? = null, // "week", "month"
    val amountThreshold: Double? = null
)

private fun parseNaturalLanguage(query: String): SearchFilter {
    val lower = query.lowercase()
    val category = when {
        Regex("food|coffee|cafe|restaurant|lunch|dinner|breakfast|eat|groceri").containsMatchIn(lower) -> "Food"
        Regex("transport|uber|taxi|bus|train|grab|mrt|fuel|gas|parking").containsMatchIn(lower) -> "Transport"
        Regex("bill|electric|water|wifi|internet|phone|utility|rent|insurance|subscription").containsMatchIn(lower) -> "Bills"
        Regex("shop|amazon|mall|lazada|shopee|cloth|shirt|shoe|buy|purchase|market").containsMatchIn(lower) -> "Shopping"
        else -> null
    }
    val timeWindow = when {
        Regex("this week|last week|past week|7 day").containsMatchIn(lower) -> "week"
        Regex("this month|last month|past month|30 day").containsMatchIn(lower) -> "month"
        else -> null
    }
    val amountMatch = Regex("over\\s*\\$?(\\d+)").find(lower)
    val amountThreshold = amountMatch?.groupValues?.get(1)?.toDoubleOrNull()
    return SearchFilter(category, timeWindow, amountThreshold)
}

private fun applyQuickFilter(chip: String): SearchFilter = when (chip) {
    "This Week" -> SearchFilter(timeWindow = "week")
    "This Month" -> SearchFilter(timeWindow = "month")
    "Food" -> SearchFilter(category = "Food")
    "Transport" -> SearchFilter(category = "Transport")
    "Bills" -> SearchFilter(category = "Bills")
    "Shopping" -> SearchFilter(category = "Shopping")
    "Over \$20" -> SearchFilter(amountThreshold = 20.0)
    else -> SearchFilter()
}

private fun filterTransactions(
    transactions: List<TransactionUIState>,
    filter: SearchFilter,
    searchQuery: String
): List<TransactionUIState> {
    return transactions.filter { tx ->
        // Category filter
        if (filter.category != null) {
            val txCat = tx.category?.lowercase() ?: ""
            if (!txCat.contains(filter.category.lowercase())) return@filter false
        }
        // Amount filter
        if (filter.amountThreshold != null) {
            val amount = tx.value ?: 0.0
            if (amount <= filter.amountThreshold) return@filter false
        }
        // Text search (if no structured filter extracted)
        if (filter.category == null && filter.timeWindow == null && filter.amountThreshold == null && searchQuery.isNotBlank()) {
            val name = tx.name?.lowercase() ?: ""
            val cat = tx.category?.lowercase() ?: ""
            if (!name.contains(searchQuery.lowercase()) && !cat.contains(searchQuery.lowercase())) return@filter false
        }
        true
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionHistoryScreen(
    transactionHistoryViewModel: TransactionHistoryViewModel = koinViewModel()
) {
    val transactions = transactionHistoryViewModel.transaction

    LaunchedEffect(null) {
        transactionHistoryViewModel.subscribe()
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeChip by remember { mutableStateOf<String?>(null) }
    var showSuggestions by remember { mutableStateOf(false) }

    val parsedFilter = remember(searchQuery, activeChip) {
        when {
            activeChip != null -> applyQuickFilter(activeChip!!)
            searchQuery.isNotBlank() -> parseNaturalLanguage(searchQuery)
            else -> SearchFilter()
        }
    }

    val filtered = remember(transactions.size, parsedFilter, searchQuery) {
        filterTransactions(transactions, parsedFilter, searchQuery)
    }

    val isFiltered = parsedFilter.category != null || parsedFilter.timeWindow != null ||
            parsedFilter.amountThreshold != null || searchQuery.isNotBlank()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F5)),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Search & History",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                if (isFiltered) {
                    Box(
                        modifier = Modifier
                            .background(PrimaryPurple, shape = RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = "Filtered", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Search bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    activeChip = null
                    showSuggestions = it.isNotBlank()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("\u2728  Search transactions...", color = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )
        }

        // NL Suggestions
        if (showSuggestions) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    NL_SUGGESTIONS.forEach { suggestion ->
                        Text(
                            text = "\u2192  $suggestion",
                            fontSize = 13.sp,
                            color = PrimaryPurple,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Quick filter chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                items(QUICK_FILTERS) { chip ->
                    FilterChip(
                        selected = activeChip == chip,
                        onClick = {
                            activeChip = if (activeChip == chip) null else chip
                            searchQuery = ""
                            showSuggestions = false
                        },
                        label = { Text(chip, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPurple,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Result count
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filtered.size} transaction${if (filtered.size != 1) "s" else ""}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }

        // Transaction items
        if (filtered.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "\uD83D\uDD0D", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "No transactions found", fontSize = 16.sp, color = Color.Gray)
                        Text(text = "Try adjusting your search or filters", fontSize = 13.sp, color = Color.LightGray)
                    }
                }
            }
        } else {
            items(filtered) { item ->
                SearchTransactionItem(item = item)
            }
        }
    }
}

@Composable
private fun SearchTransactionItem(item: TransactionUIState) {
    val categoryName = item.category?.toString() ?: "Other"
    val categoryColor = when {
        categoryName.contains("food", ignoreCase = true) ||
        categoryName.contains("eat", ignoreCase = true) ||
        categoryName.contains("restaurant", ignoreCase = true) -> CategoryFood
        categoryName.contains("transport", ignoreCase = true) ||
        categoryName.contains("travel", ignoreCase = true) -> CategoryTransport
        categoryName.contains("bill", ignoreCase = true) ||
        categoryName.contains("util", ignoreCase = true) -> CategoryBills
        categoryName.contains("shop", ignoreCase = true) ||
        categoryName.contains("market", ignoreCase = true) -> CategoryShopping
        else -> Color(0xFF999999)
    }
    val isExpense = item.type?.lowercase() != "income"
    val amountColor = if (isExpense) Color(0xFFE53935) else Color(0xFF43A047)
    val amountPrefix = if (isExpense) "-" else "+"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category color dot
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(categoryColor.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                val emoji = when {
                    categoryName.contains("food", ignoreCase = true) -> "\uD83C\uDF54"
                    categoryName.contains("transport", ignoreCase = true) -> "\uD83D\uDE97"
                    categoryName.contains("bill", ignoreCase = true) -> "\uD83D\uDCA1"
                    categoryName.contains("shop", ignoreCase = true) -> "\uD83D\uDECD"
                    else -> "\uD83D\uDCB0"
                }
                Text(text = emoji, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name ?: "Unknown",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(categoryColor.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = categoryName, fontSize = 11.sp, color = categoryColor, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.type ?: "",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
            Text(
                text = "$amountPrefix\$%.2f".format(item.value ?: 0.0),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = amountColor
            )
        }
    }
}
