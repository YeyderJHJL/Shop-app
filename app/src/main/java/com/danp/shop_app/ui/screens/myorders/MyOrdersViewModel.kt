package com.danp.shop_app.ui.screens.myorders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.repository.OrderRepository
import com.danp.shop_app.data.repository.ProductRepository
import com.danp.shop_app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OrderItemDetail(
    val productName: String,
    val quantity: Int,
    val priceAtPurchase: Double
)

data class MyOrdersUiState(
    val ordersList: List<Order> = emptyList(),
    val isLoading: Boolean = false,
    val orderDetails: Map<String, List<OrderItemDetail>> = emptyMap()
)

class MyOrdersViewModel(
    private val userRepository: UserRepository,
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository // Add productRepository to resolve names
) : ViewModel() {

    private val _orderDetails = MutableStateFlow<Map<String, List<OrderItemDetail>>>(emptyMap())

    val uiState: StateFlow<MyOrdersUiState> = combine(
        orderRepository.orders,
        userRepository.currentUserState,
        _orderDetails
    ) { orders, currentUser, details ->
        if (currentUser == null) {
            MyOrdersUiState()
        } else {
            val clientOrders = orders.filter { it.clientId == currentUser.id }
            MyOrdersUiState(
                ordersList = clientOrders,
                isLoading = false,
                orderDetails = details
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MyOrdersUiState(isLoading = true)
    )

    fun loadOrderItems(orderId: String) {
        if (_orderDetails.value.containsKey(orderId)) return // Already loaded
        
        viewModelScope.launch {
            val items = orderRepository.getOrderItems(orderId)
            
            // Map items to details resolving product names
            val itemDetails = items.map { item ->
                val product = productRepository.getProductById(item.productId)
                OrderItemDetail(
                    productName = product?.name ?: "Producto Desconocido",
                    quantity = item.quantity,
                    priceAtPurchase = item.priceAtPurchase
                )
            }
            
            val currentMap = _orderDetails.value.toMutableMap()
            currentMap[orderId] = itemDetails
            _orderDetails.value = currentMap
        }
    }
}
