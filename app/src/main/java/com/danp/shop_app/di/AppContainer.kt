package com.danp.shop_app.di

import android.content.Context
import com.danp.shop_app.data.database.ShopDatabase
import com.danp.shop_app.data.network.ApiService
import com.danp.shop_app.data.repository.CartRepository
import com.danp.shop_app.data.repository.CartRepositoryImpl
import com.danp.shop_app.data.repository.OrderRepository
import com.danp.shop_app.data.repository.OrderRepositoryImpl
import com.danp.shop_app.data.repository.ProductRepository
import com.danp.shop_app.data.repository.ProductRepositoryImpl
import com.danp.shop_app.data.repository.UserRepository
import com.danp.shop_app.data.repository.UserRepositoryImpl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface AppContainer {
    val userRepository: UserRepository
    val productRepository: ProductRepository
    val cartRepository: CartRepository
    val orderRepository: OrderRepository
    val apiService: ApiService
}

class AppContainerImpl(private val context: Context) : AppContainer {

    // Default base URL pointing to localhost of development machine from Android emulator
    private val baseUrl = "http://10.0.2.2:3000/api/"

    private val database: ShopDatabase by lazy {
        ShopDatabase.getDatabase(context)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    override val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    override val userRepository: UserRepository by lazy {
        UserRepositoryImpl(database.userDao(), apiService)
    }
    
    override val productRepository: ProductRepository by lazy {
        ProductRepositoryImpl(database.productDao(), apiService)
    }
    
    override val cartRepository: CartRepository by lazy {
        CartRepositoryImpl()
    }
    
    override val orderRepository: OrderRepository by lazy {
        OrderRepositoryImpl(database.orderDao(), database.productDao(), apiService)
    }
}
