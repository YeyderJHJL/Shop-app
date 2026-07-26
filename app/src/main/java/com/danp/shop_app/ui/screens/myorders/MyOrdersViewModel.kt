package com.danp.shop_app.ui.screens.myorders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.repository.OrderRepository
import com.danp.shop_app.data.repository.ProductRepository
import com.danp.shop_app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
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
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyOrdersUiState(isLoading = true))
    val uiState: StateFlow<MyOrdersUiState> = _uiState.asStateFlow()

    private val _orderDetails = MutableStateFlow<Map<String, List<OrderItemDetail>>>(emptyMap())

    init {
        // Collect current user and sync user orders reactively
        viewModelScope.launch {
            userRepository.currentUserState.collect { currentUser ->
                if (currentUser == null) {
                    _uiState.update { MyOrdersUiState() }
                } else {
                    orderRepository.getOrdersForClient(currentUser.id).collect { orders ->
                        _uiState.update { currentState ->
                            currentState.copy(
                                ordersList = orders,
                                isLoading = false,
                                orderDetails = _orderDetails.value
                            )
                        }
                    }
                }
            }
        }

        // Collect order details map changes
        viewModelScope.launch {
            _orderDetails.collect { details ->
                _uiState.update { currentState ->
                    currentState.copy(orderDetails = details)
                }
            }
        }
    }

    fun loadOrderItems(orderId: String) {
        if (_orderDetails.value.containsKey(orderId)) return // Already loaded
        
        viewModelScope.launch {
            val items = orderRepository.getOrderItemsForOrder(orderId)
            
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
