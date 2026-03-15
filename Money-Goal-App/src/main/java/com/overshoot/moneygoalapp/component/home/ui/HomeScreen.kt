package com.overshoot.moneygoalapp.component.home.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.overshoot.domain.model.TransactionResult
import com.overshoot.moneygoalapp.component.home.stateholder.viewmodel.HomeTransactionViewModel
import com.overshoot.moneygoalapp.theme.CategoryBills
import com.overshoot.moneygoalapp.theme.CategoryFood
import com.overshoot.moneygoalapp.theme.CategoryOthers
import com.overshoot.moneygoalapp.theme.CategoryShopping
import com.overshoot.moneygoalapp.theme.CategoryTransport
import com.overshoot.moneygoalapp.theme.MoneyGoalTheme
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    goToDashboard: () -> Unit,
    openGoalSheet: () -> Unit,
    goalPeriodList: List<Any>,
    successGoalList: List<Any>,
    failGoalList: List<Any>,
    selectedGoalPeriod: String,
    onSelectPeriod: (String) -> Unit,
    onClickGoal: (Int) -> Unit,
    openAddTransactionSheet: () -> Unit,
    homeTransactionViewModel: HomeTransactionViewModel = koinViewModel()
) {
    val transactions by homeTransactionViewModel.allTransactions.collectAsStateWithLifecycle()
    val totalSpent by homeTransactionViewModel.totalSpentThisMonth.collectAsStateWithLifecycle()
    val categorySpending by homeTransactionViewModel.categorySpending.collectAsStateWithLifecycle()
    val monthlyBudget by homeTransactionViewModel.monthlyBudget.collectAsStateWithLifecycle()
    val daysLeft = homeTransactionViewModel.getDaysLeftInMonth()

    val userName = FirebaseAuth.getInstance().currentUser?.displayName
        ?.takeIf { it.isNotBlank() } ?: "there"

    val remaining = (monthlyBudget - totalSpent).coerceAtLeast(0.0)
    val usedPercent = if (monthlyBudget > 0) (totalSpent / monthlyBudget).toFloat().coerceIn(0f, 1f) else 0f

    val now = LocalDate.now()
    val monthLabel = "${now.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)} ${now.year}"

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        homeTransactionViewModel.budgetAlert.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFFE53935),
                    contentColor = Color.White
                )
            }
        },
        containerColor = Color.Transparent
    ) { _ ->
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            HomeHeader(userName = userName, onAddClick = openAddTransactionSheet)
        }
        item {
            BudgetCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                totalSpent = totalSpent,
                budget = monthlyBudget,
                remaining = remaining,
                usedPercent = usedPercent,
                daysLeft = daysLeft
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item {
            SpendingByCategoryCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                categorySpending = categorySpending,
                monthLabel = monthLabel
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item {
            RecentTransactionsCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                transactions = transactions.filter { it.type == "Expense" }.take(5),
                onViewAll = goToDashboard
            )
        }
    }
    } // end Scaffold
}

@Composable
private fun HomeHeader(userName: String, onAddClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hello, $userName! \uD83D\uDC4B",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "Track your expenses wisely",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
        Button(
            onClick = onAddClick,
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5C35C0))
        ) {
            Text(text = "+", fontSize = 24.sp, color = Color.White, lineHeight = 24.sp)
        }
    }
}

@Composable
private fun BudgetCard(
    modifier: Modifier = Modifier,
    totalSpent: Double,
    budget: Double,
    remaining: Double,
    usedPercent: Float,
    daysLeft: Int
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF5C35C0), Color(0xFF9B72F0))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Spent This Month",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$",
                            fontSize = 20.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "\$${String.format("%,.2f", totalSpent)}",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (budget > 0) "Budget: \$${String.format("%,.0f", budget)}" else "No budget set",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    if (budget > 0) {
                        Text(
                            text = "Remaining: \$${String.format("%,.0f", remaining)}",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
                if (budget > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(
                                Color.White.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(3.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(usedPercent)
                                .height(6.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF1A0050), Color(0xFFAA88FF))
                                    ),
                                    shape = RoundedCornerShape(3.dp)
                                )
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${(usedPercent * 100).toInt()}% used",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "$daysLeft days left",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

private data class CategoryData(
    val name: String,
    val color: Color,
    val amount: Double,
    val percent: Int
)

private fun buildCategoryData(spending: Map<String, Double>): List<CategoryData> {
    val colorMap = mapOf(
        "Food" to CategoryFood,
        "Transport" to CategoryTransport,
        "Bills" to CategoryBills,
        "Shopping" to CategoryShopping
    )
    val total = spending.values.sum().takeIf { it > 0 } ?: 1.0
    return spending.entries.sortedByDescending { it.value }.map { (name, amount) ->
        CategoryData(
            name = name,
            color = colorMap[name] ?: CategoryOthers,
            amount = amount,
            percent = ((amount / total) * 100).toInt()
        )
    }
}

@Composable
private fun SpendingByCategoryCard(
    modifier: Modifier = Modifier,
    categorySpending: Map<String, Double>,
    monthLabel: String
) {
    val categories = if (categorySpending.isEmpty()) {
        listOf(
            CategoryData("Food", CategoryFood, 0.0, 0),
            CategoryData("Transport", CategoryTransport, 0.0, 0),
            CategoryData("Bills", CategoryBills, 0.0, 0),
            CategoryData("Shopping", CategoryShopping, 0.0, 0),
            CategoryData("Others", CategoryOthers, 0.0, 0),
        )
    } else {
        buildCategoryData(categorySpending)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spending by Category",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF0F0F0)
                ) {
                    Text(
                        text = monthLabel,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DonutChart(
                    modifier = Modifier.size(120.dp),
                    categories = categories
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    categories.forEach { category ->
                        CategoryRow(category = category)
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutChart(modifier: Modifier = Modifier, categories: List<CategoryData>) {
    val total = categories.sumOf { it.amount }.toFloat().takeIf { it > 0f } ?: 1f
    Canvas(modifier = modifier) {
        val strokeWidth = 28.dp.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)
        var startAngle = -90f
        val gapAngle = 4f

        val hasData = categories.any { it.amount > 0.0 }
        if (!hasData) {
            drawArc(
                color = Color(0xFFE0E0E0),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        } else {
            categories.forEach { category ->
                val sweepAngle = (category.amount.toFloat() / total) * 360f - gapAngle
                if (sweepAngle > 0f) {
                    drawArc(
                        color = category.color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    startAngle += sweepAngle + gapAngle
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(category: CategoryData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(category.color, shape = CircleShape)
            )
            Text(text = category.name, fontSize = 13.sp, color = Color.Black)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "\$${String.format("%,.0f", category.amount)}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Text(text = "${category.percent}%", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun RecentTransactionsCard(
    modifier: Modifier = Modifier,
    transactions: List<TransactionResult>,
    onViewAll: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                TextButton(onClick = onViewAll) {
                    Text(text = "View All", fontSize = 14.sp, color = Color(0xFF5C35C0))
                }
            }
            if (transactions.isEmpty()) {
                Text(
                    text = "No transactions yet",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                transactions.forEach { transaction ->
                    TransactionItem(
                        name = transaction.name ?: "Unknown",
                        subtitle = "${transaction.categoryName?.takeIf { it != "null" } ?: "Others"} \u00b7 ${transaction.id?.take(10) ?: ""}",
                        amount = "-\$${String.format("%,.2f", transaction.moneyAmount ?: 0.0)}",
                        isIncome = transaction.type == "Income"
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionItem(name: String, subtitle: String, amount: String, isIncome: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color(0xFFF5F5F5), shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.firstOrNull()?.toString() ?: "?",
                    fontSize = 18.sp,
                    color = Color.DarkGray
                )
            }
            Column {
                Text(
                    text = name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        }
        Text(
            text = amount,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isIncome) Color(0xFF2ECC71) else Color.Black
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun PreviewHomeDetailContent() {
    MoneyGoalTheme {
        HomeScreen(
            goToDashboard = {},
            openGoalSheet = {},
            goalPeriodList = listOf(),
            successGoalList = listOf(),
            failGoalList = listOf(),
            selectedGoalPeriod = "",
            onSelectPeriod = {},
            onClickGoal = {},
            openAddTransactionSheet = {}
        )
    }
}
