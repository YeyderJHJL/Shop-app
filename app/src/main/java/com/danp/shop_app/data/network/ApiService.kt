package com.danp.shop_app.data.network

import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.model.Product
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    
    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @GET("api/users/profile")
    suspend fun getUserProfile(): Response<NetworkUser>

    @GET("api/products")
    suspend fun getProducts(): Response<List<Product>>

    @POST("api/orders")
    suspend fun placeOrder(
        @Body request: OrderRequest
    ): Response<Order>

    @GET("api/orders")
    suspend fun getOrders(): Response<List<Order>>
}
