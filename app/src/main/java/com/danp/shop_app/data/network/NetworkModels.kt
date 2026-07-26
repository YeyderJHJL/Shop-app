package com.danp.shop_app.data.network

import com.danp.shop_app.data.model.Role
import com.danp.shop_app.data.model.User

data class LoginRequest(
    val email: String,
    val password: String
)

data class NetworkUser(
    val id: String,
    val email: String,
    val name: String,
    val role: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: NetworkUser
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val role: String = "CLIENT"
)

data class RegisterResponse(
    val message: String,
    val user: NetworkUser
)

data class OrderRequest(
    val items: List<OrderItemRequest>
)

data class OrderItemRequest(
    val productId: String,
    val quantity: Int
)

/**
 * Extension function to map a NetworkUser (received from API, which doesn't contain passwords)
 * to our local Database entity User (which requires password field to validate offline logins).
 */
fun NetworkUser.toDatabaseUser(password: String): User {
    val userRole = try {
        Role.valueOf(this.role.uppercase())
    } catch (e: Exception) {
        Role.CLIENT
    }
    return User(
        id = this.id,
        email = this.email,
        password = password,
        name = this.name,
        role = userRole
    )
}
