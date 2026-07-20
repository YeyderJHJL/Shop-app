package com.danp.shop_app.ui.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danp.shop_app.data.model.CartItem
import com.danp.shop_app.data.repository.CartRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val originalTotal: Double = 0.0,
    val total: Double = 0.0,
    val savings: Double = 0.0
)

class CartViewModel(
    private val cartRepository: CartRepository
) : ViewModel() {

    // Combine multiple flows from repository to create unified CartUiState
    val uiState: StateFlow<CartUiState> = combine(
        cartRepository.cartItems,
        cartRepository.getCartTotal(),
        cartRepository.getCartOriginalTotal()
    ) { items, total, originalTotal ->
        CartUiState(
            items = items,
            originalTotal = originalTotal,
            total = total,
            savings = if (originalTotal > total) originalTotal - total else 0.0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CartUiState()
    )

    fun increaseQuantity(item: CartItem) {
        if (item.quantity < item.product.stock) {
            cartRepository.addProduct(item.product, 1)
        }
    }

    fun decreaseQuantity(item: CartItem) {
        cartRepository.decreaseProductQuantity(item.product.id)
    }

    fun removeItem(item: CartItem) {
        cartRepository.removeProduct(item.product.id)
    }
}
