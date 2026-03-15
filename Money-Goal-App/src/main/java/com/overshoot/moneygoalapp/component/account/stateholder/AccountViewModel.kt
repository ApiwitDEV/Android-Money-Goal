package com.overshoot.moneygoalapp.component.account.stateholder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.overshoot.data.repository.UserPreferencesRepository
import com.overshoot.domain.usecase.authentication.LogoutUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val monthlyBudget = userPreferencesRepository.monthlyBudget
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    val userName: String
        get() = FirebaseAuth.getInstance().currentUser?.displayName ?: ""

    val userEmail: String
        get() = FirebaseAuth.getInstance().currentUser?.email ?: ""

    fun getUserInitials(): String {
        val name = userName.ifBlank { userEmail }
        return name.split(" ")
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "?" }
    }

    fun saveMonthlyBudget(budget: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            userPreferencesRepository.setMonthlyBudget(budget)
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.Default) {
            logoutUseCase.invoke()
        }
    }
}
