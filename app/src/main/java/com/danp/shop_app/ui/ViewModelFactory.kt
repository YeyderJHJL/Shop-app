package com.danp.shop_app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.danp.shop_app.ShopApplication
import com.danp.shop_app.data.repository.CartRepository
import com.danp.shop_app.data.repository.OrderRepository
import com.danp.shop_app.data.repository.ProductRepository
import com.danp.shop_app.data.repository.UserRepository
import com.danp.shop_app.ui.screens.cart.CartViewModel
import com.danp.shop_app.ui.screens.login.LoginViewModel
import com.danp.shop_app.ui.screens.main.MainViewModel
import com.danp.shop_app.ui.screens.order.OrderViewModel
import com.danp.shop_app.ui.screens.products.ProductsViewModel
import com.danp.shop_app.ui.screens.register.RegisterViewModel
import com.danp.shop_app.ui.screens.myorders.MyOrdersViewModel

import com.danp.shop_app.ui.screens.productdetail.ProductDetailViewModel

class ViewModelFactory(
    private val userRepository: UserRepository,
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(userRepository) as T
            }
            modelClass.isAssignableFrom(RegisterViewModel::class.java) -> {
                RegisterViewModel(userRepository) as T
            }
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(userRepository, cartRepository) as T
            }
            modelClass.isAssignableFrom(ProductsViewModel::class.java) -> {
                ProductsViewModel(productRepository, cartRepository) as T
            }
            modelClass.isAssignableFrom(ProductDetailViewModel::class.java) -> {
                ProductDetailViewModel(productRepository, cartRepository) as T
            }
            modelClass.isAssignableFrom(CartViewModel::class.java) -> {
                CartViewModel(cartRepository) as T
            }
            modelClass.isAssignableFrom(OrderViewModel::class.java) -> {
                OrderViewModel(userRepository, cartRepository, orderRepository) as T
            }
            modelClass.isAssignableFrom(MyOrdersViewModel::class.java) -> {
                MyOrdersViewModel(userRepository, orderRepository, productRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as ShopApplication
                val container = application.container
                return ViewModelFactory(
                    userRepository = container.userRepository,
                    productRepository = container.productRepository,
                    cartRepository = container.cartRepository,
                    orderRepository = container.orderRepository
                ).create(modelClass, extras)
            }
        }
    }
}
