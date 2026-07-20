package com.danp.shop_app.data.network

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class OrderRequest(
    val clientId: String,
    val totalAmount: Double,
    val shippingAddress: String,
    val phone: String,
    val paymentMethod: String,
    val items: List<OrderItemRequest>
)

data class OrderItemRequest(
    val productId: String,
    val quantity: Int,
    val priceAtPurchase: Double
)
