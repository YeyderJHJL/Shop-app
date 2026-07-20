package com.danp.shop_app.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.danp.shop_app.data.model.User
import com.danp.shop_app.data.repository.CartRepository
import com.danp.shop_app.data.repository.UserRepository
import com.danp.shop_app.ui.navigation.BottomBarScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MainUiState(
    val currentTab: BottomBarScreen = BottomBarScreen.Home,
    val currentUser: User? = null
)

class MainViewModel(
    private val userRepository: UserRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // Expose cart size as StateFlow to draw badge in Bottom Navigation
    val cartItemCount: StateFlow<Int> = cartRepository.cartItems
        .map { list -> list.sumOf { it.quantity } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    init {
        // Collect current user
        launchInViewModelScope()
    }

    private fun launchInViewModelScope() {
        viewModelScope.launch {
            userRepository.currentUserState.collect { user ->
                _uiState.updateCurrentUser(user)
            }
        }
    }

    private fun MutableStateFlow<MainUiState>.updateCurrentUser(user: User?) {
        value = value.copy(currentUser = user)
    }

    fun selectTab(tab: BottomBarScreen) {
        _uiState.value = _uiState.value.copy(currentTab = tab)
    }

    fun logout(onLogout: () -> Unit) {
        userRepository.logout()
        cartRepository.clearCart()
        onLogout()
    }
}
