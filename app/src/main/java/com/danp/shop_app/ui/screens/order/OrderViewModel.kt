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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderUiState(
    val shippingAddress: String = "",
    val addressError: String? = null,
    val phone: String = "",
    val phoneError: String? = null,
    val paymentMethod: String = "Tarjeta de Crédito", // Internal keys: "Tarjeta de Crédito", "Efectivo al recibir", "Transferencia"
    
    // Credit card mini-form details
    val cardNumber: String = "",
    val cardExpiration: String = "", // MM/YY
    val cardCvv: String = "", // 3 or 4 digits
    val cardName: String = "",
    val cardError: String? = null,
    
    // Pago Efectivo details
    val pagoEfectivoCode: String = "",
    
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
        // Only allow typing numbers and limit to 9 digits to prevent invalid characters in UI
        val filtered = phone.filter { it.isDigit() }.take(9)
        _uiState.update { it.copy(phone = filtered, phoneError = null, errorMessage = null) }
    }

    fun onPaymentMethodChange(method: String) {
        _uiState.update { currentState ->
            currentState.copy(
                paymentMethod = method,
                // Generate a 6-digit payment code if "Pago Efectivo" (Transferencia) is selected
                pagoEfectivoCode = if (method == "Transferencia") {
                    (100000..999999).random().toString()
                } else "",
                cardError = null
            )
        }
    }

    // Credit card form handlers
    fun onCardNumberChange(number: String) {
        val filtered = number.filter { it.isDigit() }.take(16)
        _uiState.update { it.copy(cardNumber = filtered, cardError = null) }
    }

    fun onCardExpirationChange(expiration: String) {
        var filtered = expiration.filter { it.isDigit() || it == '/' }.take(5)
        // Auto-add slash format after typing 2 digits
        if (filtered.length == 2 && !filtered.contains('/') && !expiration.endsWith('/')) {
            filtered += "/"
        }
        _uiState.update { it.copy(cardExpiration = filtered, cardError = null) }
    }

    fun onCardCvvChange(cvv: String) {
        val filtered = cvv.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(cardCvv = filtered, cardError = null) }
    }

    fun onCardNameChange(name: String) {
        val filtered = name.filter { it.isLetter() || it.isWhitespace() }
        _uiState.update { it.copy(cardName = filtered, cardError = null) }
    }

    fun placeOrder(onOrderConfirmed: () -> Unit) {
        val address = _uiState.value.shippingAddress.trim()
        val phone = _uiState.value.phone.trim()
        val method = _uiState.value.paymentMethod

        var hasError = false
        var addressError: String? = null
        var phoneError: String? = null
        var cardError: String? = null

        // 1. Shipping Address Validation (prevent punctuation-only strings like "//////")
        val alphanumericCount = address.count { it.isLetterOrDigit() }
        if (address.isBlank()) {
            addressError = "La dirección de envío es obligatoria"
            hasError = true
        } else if (alphanumericCount < 5) {
            addressError = "Ingrese una dirección de envío válida (debe incluir letras y números)"
            hasError = true
        }

        // 2. Phone Validation (must contain exactly 9 numeric digits)
        if (phone.isBlank()) {
            phoneError = "El teléfono de contacto es obligatorio"
            hasError = true
        } else if (phone.length != 9 || !phone.all { it.isDigit() }) {
            phoneError = "El teléfono debe consistir de exactamente 9 dígitos numéricos"
            hasError = true
        }

        // 3. Credit Card Form Validation
        if (method == "Tarjeta de Crédito") {
            val num = _uiState.value.cardNumber.trim()
            val exp = _uiState.value.cardExpiration.trim()
            val cvv = _uiState.value.cardCvv.trim()
            val name = _uiState.value.cardName.trim()

            if (num.length != 16 || !num.all { it.isDigit() }) {
                cardError = "El número de tarjeta debe tener exactamente 16 dígitos"
                hasError = true
            } else if (exp.length != 5 || !exp.contains("/")) {
                cardError = "Formato de expiración incorrecto (MM/YY)"
                hasError = true
            } else {
                val parts = exp.split("/")
                val month = parts.firstOrNull()?.toIntOrNull() ?: 0
                if (month !in 1..12) {
                    cardError = "Mes de expiración inválido (01 - 12)"
                    hasError = true
                }
            }
            
            if (cardError == null && (cvv.length !in 3..4 || !cvv.all { it.isDigit() })) {
                cardError = "El CVV debe tener 3 o 4 dígitos numéricos"
                hasError = true
            } else if (cardError == null && (name.isBlank() || !name.all { it.isLetter() || it.isWhitespace() } || name.count { it.isLetter() } < 3)) {
                cardError = "El nombre del titular debe contener solo letras y al menos 3 caracteres"
                hasError = true
            }
        }

        if (hasError) {
            _uiState.update { 
                it.copy(
                    addressError = addressError, 
                    phoneError = phoneError,
                    cardError = cardError
                ) 
            }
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
