package com.danp.shop_app.data.repository

import com.danp.shop_app.data.database.OrderDao
import com.danp.shop_app.data.database.ProductDao
import com.danp.shop_app.data.model.CartItem
import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.model.OrderItem
import com.danp.shop_app.data.model.OrderStatus
import com.danp.shop_app.data.network.ApiService
import com.danp.shop_app.data.network.OrderItemRequest
import com.danp.shop_app.data.network.OrderRequest
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

interface OrderRepository {
    val orders: Flow<List<Order>>
    suspend fun placeOrder(
        clientId: String,
        cartItems: List<CartItem>,
        shippingAddress: String,
        phone: String,
        paymentMethod: String
    ): Result<Order>
    suspend fun getOrderItems(orderId: String): List<OrderItem>
}

class OrderRepositoryImpl(
    private val orderDao: OrderDao,
    private val productDao: ProductDao,
    private val apiService: ApiService
) : OrderRepository {

    override val orders: Flow<List<Order>> = orderDao.getOrders()

    override suspend fun placeOrder(
        clientId: String,
        cartItems: List<CartItem>,
        shippingAddress: String,
        phone: String,
        paymentMethod: String
    ): Result<Order> {
        if (cartItems.isEmpty()) {
            return Result.failure(Exception("El carrito está vacío"))
        }

        val totalAmount = cartItems.sumOf { it.product.currentPrice * it.quantity }
        
        // Prepare API request DTOs
        val orderItemRequests = cartItems.map { item ->
            OrderItemRequest(
                productId = item.product.id,
                quantity = item.quantity,
                priceAtPurchase = item.product.currentPrice
            )
        }
        val request = OrderRequest(
            clientId = clientId,
            totalAmount = totalAmount,
            shippingAddress = shippingAddress,
            phone = phone,
            paymentMethod = paymentMethod,
            items = orderItemRequests
        )

        return try {
            // 1. Try to register order in backend REST API
            val response = apiService.placeOrder(request)
            if (response.isSuccessful && response.body() != null) {
                val order = response.body()!!
                // Save returned order in local Room DB
                orderDao.insertOrder(order)
                // Save associated order items locally
                val items = cartItems.map { item ->
                    OrderItem(
                        id = UUID.randomUUID().toString(),
                        orderId = order.id,
                        productId = item.product.id,
                        quantity = item.quantity,
                        priceAtPurchase = item.product.currentPrice
                    )
                }
                orderDao.insertOrderItems(items)
                
                // Reduce stock in local Room database
                items.forEach { item ->
                    productDao.reduceStock(item.productId, item.quantity)
                }
                
                Result.success(order)
            } else {
                // Server returned error, fallback to local only purchase
                placeOrderLocalFallback(clientId, cartItems)
            }
        } catch (e: Exception) {
            // Network failure or server offline, save local only so user can see it
            placeOrderLocalFallback(clientId, cartItems)
        }
    }

    private suspend fun placeOrderLocalFallback(
        clientId: String,
        cartItems: List<CartItem>
    ): Result<Order> {
        val orderId = UUID.randomUUID().toString()
        val totalAmount = cartItems.sumOf { it.product.currentPrice * it.quantity }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        val newOrder = Order(
            id = orderId,
            clientId = clientId,
            totalAmount = totalAmount,
            status = OrderStatus.PENDING,
            createdAt = "$currentDate (Offline)"
        )

        val items = cartItems.map { item ->
            OrderItem(
                id = UUID.randomUUID().toString(),
                orderId = orderId,
                productId = item.product.id,
                quantity = item.quantity,
                priceAtPurchase = item.product.currentPrice
            )
        }

        return try {
            orderDao.insertOrder(newOrder)
            orderDao.insertOrderItems(items)
            
            // Reduce stock in local Room database
            items.forEach { item ->
                productDao.reduceStock(item.productId, item.quantity)
            }
            
            Result.success(newOrder)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getOrderItems(orderId: String): List<OrderItem> {
        return try {
            orderDao.getOrderItems(orderId)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
