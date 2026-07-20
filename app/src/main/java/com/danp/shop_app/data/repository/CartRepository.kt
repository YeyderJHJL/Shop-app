package com.danp.shop_app.data.repository

import com.danp.shop_app.data.model.CartItem
import com.danp.shop_app.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

interface CartRepository {
    val cartItems: StateFlow<List<CartItem>>
    fun addProduct(product: Product, quantity: Int = 1)
    fun removeProduct(productId: String)
    fun decreaseProductQuantity(productId: String)
    fun clearCart()
    fun getCartTotal(): Flow<Double>
    fun getCartOriginalTotal(): Flow<Double>
}

class CartRepositoryImpl : CartRepository {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    override val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    override fun addProduct(product: Product, quantity: Int) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == product.id }

        if (index != -1) {
            val existingItem = currentList[index]
            val newQuantity = existingItem.quantity + quantity
            if (newQuantity <= product.stock) {
                currentList[index] = existingItem.copy(quantity = newQuantity)
            }
        } else {
            if (quantity <= product.stock) {
                currentList.add(CartItem(product, quantity))
            }
        }
        _cartItems.value = currentList
    }

    override fun removeProduct(productId: String) {
        val currentList = _cartItems.value.toMutableList()
        currentList.removeAll { it.product.id == productId }
        _cartItems.value = currentList
    }

    override fun decreaseProductQuantity(productId: String) {
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == productId }

        if (index != -1) {
            val existingItem = currentList[index]
            if (existingItem.quantity > 1) {
                currentList[index] = existingItem.copy(quantity = existingItem.quantity - 1)
            } else {
                currentList.removeAt(index)
            }
            _cartItems.value = currentList
        }
    }

    override fun clearCart() {
        _cartItems.value = emptyList()
    }

    override fun getCartTotal(): Flow<Double> {
        return _cartItems.map { items ->
            items.sumOf { it.product.currentPrice * it.quantity }
        }
    }

    override fun getCartOriginalTotal(): Flow<Double> {
        return _cartItems.map { items ->
            items.sumOf { it.product.originalPrice * it.quantity }
        }
    }
}
