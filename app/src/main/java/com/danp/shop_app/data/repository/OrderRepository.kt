package com.danp.shop_app.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.danp.shop_app.data.database.OrderDao
import com.danp.shop_app.data.database.ProductDao
import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.model.OrderItem
import com.danp.shop_app.data.network.ApiService
import com.danp.shop_app.data.network.OrderItemRequest
import com.danp.shop_app.data.network.OrderRequest
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface OrderRepository {
    fun getOrdersForClient(clientId: String): Flow<List<Order>>
    suspend fun placeOrder(
        clientId: String,
        items: List<OrderItem>,
        totalAmount: Double,
        shippingAddress: String,
        phone: String,
        paymentMethod: String
    ): Result<Order>
    suspend fun getOrderItemsForOrder(orderId: String): List<OrderItem>
}

class OrderRepositoryImpl(
    private val orderDao: OrderDao,
    private val productDao: ProductDao,
    private val apiService: ApiService
) : OrderRepository {

    override fun getOrdersForClient(clientId: String): Flow<List<Order>> {
        return orderDao.getOrdersForClient(clientId)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun placeOrder(
        clientId: String,
        items: List<OrderItem>,
        totalAmount: Double,
        shippingAddress: String,
        phone: String,
        paymentMethod: String
    ): Result<Order> {
        val newOrder = Order(
            id = UUID.randomUUID().toString(),
            clientId = clientId,
            totalAmount = totalAmount,
            status = com.danp.shop_app.data.model.OrderStatus.PENDING,
            createdAt = java.time.Instant.now().toString()
        )

        // Deduct local product stock
        items.forEach { item ->
            productDao.reduceStock(item.productId, item.quantity)
        }

        return try {
            // Map request for Render REST API call (simplified layout without address/phone as database does not require them)
            val networkItems = items.map { item ->
                OrderItemRequest(
                    productId = item.productId,
                    quantity = item.quantity
                )
            }
            val orderRequest = OrderRequest(items = networkItems)

            val response = apiService.placeOrder(orderRequest)
            if (response.isSuccessful && response.body() != null) {
                val apiOrder = response.body()!!
                
                // Cache Order and OrderItems details locally in Room
                orderDao.insertOrder(apiOrder)
                orderDao.insertOrderItems(items.map { it.copy(orderId = apiOrder.id) })
                Result.success(apiOrder)
            } else {
                // If API returns an error, fallback to saving the order locally in Room
                saveOrderLocally(newOrder, items)
            }
        } catch (e: Exception) {
            // Connection failed or server offline, save order locally in Room (offline mode)
            saveOrderLocally(newOrder, items)
        }
    }

    private suspend fun saveOrderLocally(order: Order, items: List<OrderItem>): Result<Order> {
        orderDao.insertOrder(order)
        orderDao.insertOrderItems(items.map { it.copy(orderId = order.id) })
        return Result.success(order)
    }

    override suspend fun getOrderItemsForOrder(orderId: String): List<OrderItem> {
        return orderDao.getOrderItems(orderId)
    }
}
