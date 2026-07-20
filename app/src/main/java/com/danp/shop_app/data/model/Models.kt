package com.danp.shop_app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import java.util.UUID

enum class Role {
    CLIENT,
    ADMIN
}

enum class OrderStatus {
    PENDING,
    COMPLETED,
    CANCELLED
}

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val email: String,
    val password: String,
    val name: String,
    val role: Role = Role.CLIENT
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String? = null,
    val originalPrice: Double,
    val currentPrice: Double,
    val stock: Int,
    val expirationDate: String? = null, // ISO string
    val adminId: String,
    val imageUrl: String? = null
) {
    // Helper to calculate discount percentage
    val discountPercentage: Double
        get() = if (originalPrice > 0 && currentPrice < originalPrice) {
            ((originalPrice - currentPrice) / originalPrice) * 100
        } else {
            0.0
        }
}

@Entity(tableName = "offers")
data class Offer(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val productId: String,
    val discountPercentage: Double,
    val startDate: String,
    val endDate: String
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val clientId: String,
    val totalAmount: Double,
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAt: String
)

@Entity(tableName = "order_items")
data class OrderItem(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val orderId: String,
    val productId: String,
    val quantity: Int,
    val priceAtPurchase: Double
)

// UI and business logic helper models (not database entities)
data class CartItem(
    val product: Product,
    val quantity: Int
)

// Room type converters for enum classes
class Converters {
    @TypeConverter
    fun fromRole(role: Role): String = role.name

    @TypeConverter
    fun toRole(value: String): Role = Role.valueOf(value)

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = OrderStatus.valueOf(value)
}
