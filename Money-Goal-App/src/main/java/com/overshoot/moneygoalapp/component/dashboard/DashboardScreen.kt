package com.overshoot.moneygoalapp.component.dashboard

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.overshoot.moneygoalapp.theme.AlertGreen
import com.overshoot.moneygoalapp.theme.AlertGreenBorder
import com.overshoot.moneygoalapp.theme.AlertOrange
import com.overshoot.moneygoalapp.theme.AlertOrangeBorder
import com.overshoot.moneygoalapp.theme.AlertPurple
import com.overshoot.moneygoalapp.theme.AlertPurpleBorder
import com.overshoot.moneygoalapp.theme.PrimaryPurple
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardScreen(viewModel: DashboardViewModel = koinViewModel()) {
    val insights by viewModel.insights.collectAsStateWithLifecycle()
    val monthlyTrend by viewModel.monthlyTrend.collectAsStateWithLifecycle()

    var selectedPeriod by remember { mutableStateOf("Month") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F5)),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Analytics",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Month", "Year").forEach { period ->
                        Button(
                            onClick = { selectedPeriod = period },
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedPeriod == period) PrimaryPurple else Color.White,
                                contentColor = if (selectedPeriod == period) Color.White else Color.Black
                            )
                        ) {
                            Text(text = period, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // AI-Powered Insights
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "\uD83D\uDCA1", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI-Powered Insights",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                    insights.forEach { insight ->
                        InsightCardItem(insight = insight)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }

        // Monthly Spending Trend
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Monthly Spending Trend",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (monthlyTrend.isNotEmpty()) {
                        LineChart(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            data = monthlyTrend
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // X-axis labels
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            monthlyTrend.forEach { point ->
                                Text(
                                    text = point.label,
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Add transactions to see the trend",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCardItem(insight: InsightCard) {
    val (bgColor, borderColor, icon) = when (insight.type) {
        InsightType.ALERT -> Triple(AlertOrange, AlertOrangeBorder, "\u26A0\uFE0F")
        InsightType.PROGRESS -> Triple(AlertGreen, AlertGreenBorder, "\uD83D\uDCC8")
        InsightType.GOAL -> Triple(AlertPurple, AlertPurpleBorder, "\uD83C\uDFAF")
    }
    val textColor = when (insight.type) {
        InsightType.ALERT -> AlertOrangeBorder
        InsightType.PROGRESS -> AlertGreenBorder
        InsightType.GOAL -> AlertPurpleBorder
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = icon, fontSize = 16.sp)
            Column {
                Text(
                    text = insight.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
                Text(text = insight.message, fontSize = 13.sp, color = textColor)
                Text(text = insight.suggestion, fontSize = 12.sp, color = textColor.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
private fun LineChart(
    modifier: Modifier = Modifier,
    data: List<MonthlySpending>
) {
    Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas

        val maxAmount = data.maxOf { it.amount }.takeIf { it > 0 } ?: 1.0
        val stepX = size.width / (data.size - 1).toFloat()
        val paddingTop = 16.dp.toPx()
        val paddingBottom = 16.dp.toPx()
        val chartHeight = size.height - paddingTop - paddingBottom

        val points = data.mapIndexed { index, point ->
            val x = index * stepX
            val y = paddingTop + chartHeight * (1f - (point.amount / maxAmount).toFloat())
            Offset(x, y.toFloat())
        }

        // Draw line
        val path = Path()
        points.forEachIndexed { index, point ->
            if (index == 0) path.moveTo(point.x, point.y)
            else path.lineTo(point.x, point.y)
        }
        drawPath(
            path = path,
            color = Color(0xFF5B4FCF),
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Draw dots
        points.forEach { point ->
            drawCircle(
                color = Color(0xFF5B4FCF),
                radius = 5.dp.toPx(),
                center = point
            )
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = point
            )
        }
    }
}
