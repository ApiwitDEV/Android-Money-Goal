package com.overshoot.moneygoalapp.component.home.stateholder.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.overshoot.data.datasource.onFailure
import com.overshoot.data.datasource.onSuccess
import com.overshoot.data.repository.CategoryRepository
import com.overshoot.data.repository.UserPreferencesRepository
import com.overshoot.domain.model.TransactionResult
import com.overshoot.domain.usecase.transaction.AddTransactionUseCase
import com.overshoot.domain.usecase.transaction.SubscribeTransactionUseCase
import com.overshoot.moneygoalapp.component.home.uistatemodel.CategoryUIState
import com.overshoot.moneygoalapp.component.home.upstreamdatamodel.AddTransactionData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

class HomeTransactionViewModel(
    private val addTransactionUseCase: AddTransactionUseCase,
    private val categoryRepository: CategoryRepository,
    private val subscribeTransactionUseCase: SubscribeTransactionUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _categoryList = MutableStateFlow<List<CategoryUIState>>(listOf())
    val categoryList = _categoryList.asStateFlow()

    private val _addTransactionLoading = MutableStateFlow(false)
    val addTransactionLoading = _addTransactionLoading.asStateFlow()

    private val _allTransactions = MutableStateFlow<List<TransactionResult>>(listOf())
    val allTransactions = _allTransactions.asStateFlow()

    private val _totalSpentThisMonth = MutableStateFlow(0.0)
    val totalSpentThisMonth = _totalSpentThisMonth.asStateFlow()

    private val _categorySpending = MutableStateFlow<Map<String, Double>>(emptyMap())
    val categorySpending = _categorySpending.asStateFlow()

    val monthlyBudget = userPreferencesRepository.monthlyBudget
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    private val _budgetAlert = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val budgetAlert = _budgetAlert.asSharedFlow()

    private var lastAlertLevel = 0 // 0=none, 1=80%, 2=100%

    init {
        subscribeTransactions()
    }

    private fun subscribeTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            subscribeTransactionUseCase.invoke().collectLatest { transactions ->
                _allTransactions.value = transactions
                updateMonthlyStats(transactions)
            }
        }
    }

    private fun updateMonthlyStats(transactions: List<TransactionResult>) {
        val currentYear = LocalDate.now().year
        val currentMonth = LocalDate.now().monthValue

        val thisMonthExpenses = transactions.filter { transaction ->
            transaction.type == "Expense" && transaction.moneyAmount != null &&
                    runCatching {
                        // createAt format: "2025-01-30T..." — parse year-month
                        val dateStr = transaction.id ?: ""
                        if (dateStr.length >= 7) {
                            val year = dateStr.substring(0, 4).toInt()
                            val month = dateStr.substring(5, 7).toInt()
                            year == currentYear && month == currentMonth
                        } else true
                    }.getOrElse { true }
        }

        val totalSpent = thisMonthExpenses.sumOf { it.moneyAmount ?: 0.0 }
        _totalSpentThisMonth.value = totalSpent

        val spendingMap = mutableMapOf<String, Double>()
        thisMonthExpenses.forEach { transaction ->
            val category = transaction.categoryName?.takeIf { it != "null" } ?: "Others"
            spendingMap[category] = (spendingMap[category] ?: 0.0) + (transaction.moneyAmount ?: 0.0)
        }
        _categorySpending.value = spendingMap

        checkBudgetAlert(totalSpent)
    }

    private fun checkBudgetAlert(totalSpent: Double) {
        val budget = monthlyBudget.value
        if (budget <= 0) return
        val percent = totalSpent / budget
        viewModelScope.launch {
            when {
                percent >= 1.0 && lastAlertLevel < 2 -> {
                    lastAlertLevel = 2
                    _budgetAlert.emit("\u26A0\uFE0F Alert: You've exceeded your monthly budget!")
                }
                percent >= 0.8 && lastAlertLevel < 1 -> {
                    lastAlertLevel = 1
                    _budgetAlert.emit("\u26A0\uFE0F Warning: You've used ${(percent * 100).toInt()}% of your budget")
                }
                percent < 0.8 -> {
                    lastAlertLevel = 0
                }
            }
        }
    }

    fun getDaysLeftInMonth(): Int {
        val now = LocalDate.now()
        val lastDay = YearMonth.now().atEndOfMonth()
        return ChronoUnit.DAYS.between(now, lastDay).toInt() + 1
    }

    fun addTransaction(transaction: AddTransactionData) {
        _addTransactionLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            addTransactionUseCase.invoke(
                name = transaction.name,
                categoryId = transaction.categoryId,
                remark = transaction.remark,
                type = transaction.type,
                value = transaction.value
            )
                .onSuccess {
                    _addTransactionLoading.value = false
                    Log.d("add_transaction", it.toString())
                }
                .onFailure {
                    _addTransactionLoading.value = false
                    Log.d("add_transaction", it)
                }
        }
    }

    fun getAllCategory() {
        viewModelScope.launch(Dispatchers.IO) {
            categoryRepository.subscribeCategory()
                .collectLatest {
                    _categoryList.value = it.map { category ->
                        CategoryUIState(
                            id = category.id ?: "",
                            name = category.name ?: ""
                        )
                    }
                }
        }
    }
}
