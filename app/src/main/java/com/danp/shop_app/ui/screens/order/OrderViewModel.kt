package com.danp.shop_app.ui.screens.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danp.shop_app.data.model.CartItem
import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.repository.CartRepository
import com.danp.shop_app.data.repository.OrderRepository
import com.danp.shop_app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderUiState(
    val shippingAddress: String = "",
    val addressError: String? = null,
    val phone: String = "",
    val phoneError: String? = null,
    val paymentMethod: String = "Tarjeta de Crédito", // Default
    val isPlacingOrder: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class OrderViewModel(
    private val userRepository: UserRepository,
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    // Grab cart items to summarize before paying
    val cartItems: StateFlow<List<CartItem>> = cartRepository.cartItems

    // Grab total amount
    val totalAmount: StateFlow<Double> = cartRepository.getCartTotal()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    fun onAddressChange(address: String) {
        _uiState.update { it.copy(shippingAddress = address, addressError = null, errorMessage = null) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phone = phone, phoneError = null, errorMessage = null) }
    }

    fun onPaymentMethodChange(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun placeOrder(onOrderConfirmed: () -> Unit) {
        val address = _uiState.value.shippingAddress.trim()
        val phone = _uiState.value.phone.trim()
        val method = _uiState.value.paymentMethod

        var hasError = false
        var addressError: String? = null
        var phoneError: String? = null

        if (address.isBlank()) {
            addressError = "La dirección de envío es obligatoria"
            hasError = true
        }

        if (phone.isBlank()) {
            phoneError = "El teléfono de contacto es obligatorio"
            hasError = true
        } else if (phone.length < 7) {
            phoneError = "Ingrese un número telefónico válido"
            hasError = true
        }

        if (hasError) {
            _uiState.update { it.copy(addressError = addressError, phoneError = phoneError) }
            return
        }

        val currentUser = userRepository.currentUserState.value
        if (currentUser == null) {
            _uiState.update { it.copy(errorMessage = "Sesión no válida. Inicie sesión de nuevo.") }
            return
        }

        val items = cartItems.value
        if (items.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "El carrito de compras está vacío") }
            return
        }

        _uiState.update { it.copy(isPlacingOrder = true, errorMessage = null) }

        val orderItems = items.map { cartItem ->
            com.danp.shop_app.data.model.OrderItem(
                orderId = "",
                productId = cartItem.product.id,
                quantity = cartItem.quantity,
                priceAtPurchase = cartItem.product.currentPrice
            )
        }

        viewModelScope.launch {
            val result = orderRepository.placeOrder(
                clientId = currentUser.id,
                items = orderItems,
                totalAmount = totalAmount.value,
                shippingAddress = address,
                phone = phone,
                paymentMethod = method
            )

            result.onSuccess {
                // Order placed successfully! Clear cart
                cartRepository.clearCart()
                _uiState.update { it.copy(isPlacingOrder = false, isSuccess = true) }
                onOrderConfirmed()
            }.onFailure { exception ->
                _uiState.update { it.copy(isPlacingOrder = false, errorMessage = exception.message) }
            }
        }
    }
}
