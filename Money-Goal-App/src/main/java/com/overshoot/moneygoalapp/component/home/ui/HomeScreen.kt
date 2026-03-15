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
import androidx.compose.runtime.Composable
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
import com.overshoot.moneygoalapp.component.home.uistatemodel.GoalItemUIState
import com.overshoot.moneygoalapp.component.home.uistatemodel.GoalPeriodItemUIState
import com.overshoot.moneygoalapp.theme.MoneyGoalTheme

@Composable
fun HomeScreen(
    goToDashboard: () -> Unit,
    openGoalSheet: () -> Unit,
    goalPeriodList: List<GoalPeriodItemUIState>,
    successGoalList: List<GoalItemUIState>,
    failGoalList: List<GoalItemUIState>,
    selectedGoalPeriod: String,
    onSelectPeriod: (String) -> Unit,
    onClickGoal: (Int) -> Unit,
    openAddTransactionSheet: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            HomeHeader(onAddClick = openAddTransactionSheet)
        }
        item {
            BudgetCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                totalSpent = 2847.0,
                budget = 3500.0,
                remaining = 653.0,
                usedPercent = 0.813f,
                daysLeft = 9
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item {
            SpendingByCategoryCard(modifier = Modifier.padding(horizontal = 16.dp))
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item {
            RecentTransactionsCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                transactions = successGoalList,
                onViewAll = goToDashboard
            )
        }
    }
}

@Composable
private fun HomeHeader(onAddClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hello, Sarah! \uD83D\uDC4B",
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
                    text = "\$${String.format("%,.0f", totalSpent)}",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Budget: \$${String.format("%,.0f", budget)}",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "Remaining: \$${String.format("%,.0f", remaining)}",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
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

private data class CategoryData(
    val name: String,
    val color: Color,
    val amount: Int,
    val percent: Int
)

@Composable
private fun SpendingByCategoryCard(modifier: Modifier = Modifier) {
    val categories = listOf(
        CategoryData("Food", Color(0xFFFF4444), 1150, 40),
        CategoryData("Transport", Color(0xFF4488FF), 680, 24),
        CategoryData("Bills", Color(0xFF44CC44), 520, 18),
        CategoryData("Shopping", Color(0xFFFFCC44), 350, 12),
        CategoryData("Others", Color(0xFF999999), 147, 6),
    )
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
                        text = "January 2025",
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
    val total = categories.sumOf { it.amount }.toFloat()
    Canvas(modifier = modifier) {
        val strokeWidth = 28.dp.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)
        var startAngle = -90f
        val gapAngle = 4f

        categories.forEach { category ->
            val sweepAngle = (category.amount / total) * 360f - gapAngle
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
                text = "\$${category.amount}",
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
    transactions: List<GoalItemUIState>,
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
                listOf(
                    Triple("Starbucks Coffee", "Food \u00b7 Today", "-\$8.75"),
                    Triple("Netflix", "Bills \u00b7 Yesterday", "-\$15.99"),
                    Triple("Salary", "Income \u00b7 Mar 1", "+\$3,500.00"),
                ).forEach { (name, subtitle, amount) ->
                    TransactionItem(name = name, subtitle = subtitle, amount = amount)
                }
            } else {
                transactions.forEach { item ->
                    TransactionItem(
                        name = item.name,
                        subtitle = "${item.objective} \u00b7 ${item.period}",
                        amount = "-\$${item.target}"
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionItem(name: String, subtitle: String, amount: String) {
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
                Text(text = name.first().toString(), fontSize = 18.sp, color = Color.DarkGray)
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
            color = if (amount.startsWith("+")) Color(0xFF2ECC71) else Color.Black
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
