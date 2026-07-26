package com.danp.shop_app.di

import android.content.Context
import com.danp.shop_app.data.database.ShopDatabase
import com.danp.shop_app.data.local.SessionManager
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
    val sessionManager: SessionManager
}

class AppContainerImpl(private val context: Context) : AppContainer {

    // Backend REST API url on Render
    private val baseUrl = "https://shop-back-o6wo.onrender.com/"

    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    private val database: ShopDatabase by lazy {
        ShopDatabase.getDatabase(context)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        // Interceptor to append Authorization JWT Bearer token to requests
        val authInterceptor = okhttp3.Interceptor { chain ->
            val builder = chain.request().newBuilder()
            val token = sessionManager.getAuthToken()
            if (!token.isNullOrEmpty()) {
                builder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(builder.build())
        }

        OkHttpClient.Builder()
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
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
        UserRepositoryImpl(database.userDao(), apiService, sessionManager)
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
