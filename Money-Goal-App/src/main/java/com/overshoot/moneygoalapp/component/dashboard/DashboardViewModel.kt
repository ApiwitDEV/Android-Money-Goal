package com.overshoot.moneygoalapp.component.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.overshoot.data.repository.UserPreferencesRepository
import com.overshoot.domain.model.TransactionResult
import com.overshoot.domain.usecase.transaction.SubscribeTransactionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class InsightCard(
    val type: InsightType,
    val title: String,
    val message: String,
    val suggestion: String
)

enum class InsightType { ALERT, PROGRESS, GOAL }

data class MonthlySpending(val label: String, val amount: Double)

class DashboardViewModel(
    private val subscribeTransactionUseCase: SubscribeTransactionUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _allTransactions = MutableStateFlow<List<TransactionResult>>(listOf())

    private val _insights = MutableStateFlow<List<InsightCard>>(listOf())
    val insights = _insights.asStateFlow()

    private val _monthlyTrend = MutableStateFlow<List<MonthlySpending>>(listOf())
    val monthlyTrend = _monthlyTrend.asStateFlow()

    val monthlyBudget = userPreferencesRepository.monthlyBudget
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    init {
        subscribeTransactions()
    }

    private fun subscribeTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            subscribeTransactionUseCase.invoke().collectLatest { transactions ->
                _allTransactions.value = transactions
                updateTrend(transactions)
                updateInsights(transactions)
            }
        }
    }

    private fun updateTrend(transactions: List<TransactionResult>) {
        val now = LocalDate.now()
        val trend = (5 downTo 0).map { monthsBack ->
            val month = YearMonth.now().minusMonths(monthsBack.toLong())
            val label = month.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
            val total = transactions
                .filter { it.type == "Expense" && it.moneyAmount != null }
                .filter { transaction ->
                    runCatching {
                        val id = transaction.id ?: ""
                        if (id.length >= 7) {
                            val year = id.substring(0, 4).toInt()
                            val m = id.substring(5, 7).toInt()
                            YearMonth.of(year, m) == month
                        } else month == YearMonth.now()
                    }.getOrElse { month == YearMonth.now() }
                }
                .sumOf { it.moneyAmount ?: 0.0 }
            MonthlySpending(label = label, amount = total)
        }
        _monthlyTrend.value = trend
    }

    private fun updateInsights(transactions: List<TransactionResult>) {
        val now = LocalDate.now()
        val currentMonth = YearMonth.now()
        val prevMonth = currentMonth.minusMonths(1)

        fun monthExpenses(month: YearMonth): List<TransactionResult> =
            transactions.filter { t ->
                t.type == "Expense" && t.moneyAmount != null &&
                        runCatching {
                            val id = t.id ?: ""
                            if (id.length >= 7) {
                                val year = id.substring(0, 4).toInt()
                                val m = id.substring(5, 7).toInt()
                                YearMonth.of(year, m) == month
                            } else month == currentMonth
                        }.getOrElse { month == currentMonth }
            }

        val currentExpenses = monthExpenses(currentMonth)
        val prevExpenses = monthExpenses(prevMonth)

        val currentByCategory = currentExpenses.groupBy {
            it.categoryName?.takeIf { n -> n != "null" } ?: "Others"
        }.mapValues { it.value.sumOf { t -> t.moneyAmount ?: 0.0 } }

        val prevByCategory = prevExpenses.groupBy {
            it.categoryName?.takeIf { n -> n != "null" } ?: "Others"
        }.mapValues { it.value.sumOf { t -> t.moneyAmount ?: 0.0 } }

        val cards = mutableListOf<InsightCard>()

        // High spending alert: any category > 25% above prior month
        currentByCategory.forEach { (category, amount) ->
            val prev = prevByCategory[category] ?: 0.0
            if (prev > 0 && amount > prev * 1.25) {
                val pct = ((amount - prev) / prev * 100).toInt()
                cards.add(
                    InsightCard(
                        type = InsightType.ALERT,
                        title = "High Spending Alert",
                        message = "You spent $pct% more on $category this month.",
                        suggestion = "Consider reviewing your $category spending."
                    )
                )
            }
        }

        // Progress: any category decreased
        prevByCategory.forEach { (category, prevAmount) ->
            val current = currentByCategory[category] ?: 0.0
            if (prevAmount > 0 && current < prevAmount * 0.85) {
                val pct = ((prevAmount - current) / prevAmount * 100).toInt()
                cards.add(
                    InsightCard(
                        type = InsightType.PROGRESS,
                        title = "Great Progress!",
                        message = "$category costs decreased by $pct%.",
                        suggestion = "Keep up the good work!"
                    )
                )
            }
        }

        // Budget goal card
        val budget = monthlyBudget.value
        val totalSpent = currentExpenses.sumOf { it.moneyAmount ?: 0.0 }
        if (budget > 0) {
            val pct = ((totalSpent / budget) * 100).toInt()
            val remaining = (budget - totalSpent).coerceAtLeast(0.0)
            cards.add(
                InsightCard(
                    type = InsightType.GOAL,
                    title = "Budget Goal",
                    message = "You're $pct% towards your monthly goal.",
                    suggestion = "You can spend \$${String.format("%,.0f", remaining)} more this month."
                )
            )
        }

        if (cards.isEmpty()) {
            cards.add(
                InsightCard(
                    type = InsightType.GOAL,
                    title = "Getting Started",
                    message = "Add transactions to see your spending insights.",
                    suggestion = "Set a monthly budget in Settings to track your progress."
                )
            )
        }

        _insights.value = cards
    }
}
