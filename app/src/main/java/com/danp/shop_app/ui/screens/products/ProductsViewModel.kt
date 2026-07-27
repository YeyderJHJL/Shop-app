package com.danp.shop_app.ui.screens.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danp.shop_app.data.model.Product
import com.danp.shop_app.data.repository.CartRepository
import com.danp.shop_app.data.repository.ProductRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class ProductUiModel(
    val product: Product,
    val quantityInCart: Int
)

class ProductsViewModel(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Dynamically query products based on search term and combine with live cart quantities
    @OptIn(ExperimentalCoroutinesApi::class)
    private val _productsFlow = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                productRepository.getProducts()
            } else {
                productRepository.searchProducts(query)
            }
        }

    val productsList: StateFlow<List<ProductUiModel>> = combine(
        _productsFlow,
        cartRepository.cartItems
    ) { products, cartItems ->
        products.map { product ->
            val cartItem = cartItems.find { it.product.id == product.id }
            ProductUiModel(
                product = product,
                quantityInCart = cartItem?.quantity ?: 0
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun addProductToCart(product: Product) {
        // Find existing quantity in cart
        val currentCartItem = cartRepository.cartItems.value.find { it.product.id == product.id }
        val currentQty = currentCartItem?.quantity ?: 0
        if (currentQty < product.stock) {
            cartRepository.addProduct(product, 1)
        }
    }
}
