package com.danp.shop_app.data.network

import com.danp.shop_app.data.model.Order
import com.danp.shop_app.data.model.Product
import com.danp.shop_app.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("users/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<User>

    @POST("users/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<User>

    @GET("products")
    suspend fun getProducts(): Response<List<Product>>

    @POST("orders")
    suspend fun placeOrder(
        @Body request: OrderRequest
    ): Response<Order>

    @GET("orders")
    suspend fun getOrders(
        @Query("clientId") clientId: String
    ): Response<List<Order>>
}
