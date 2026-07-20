package com.danp.shop_app.ui.screens.productdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danp.shop_app.data.model.Product
import com.danp.shop_app.data.repository.CartRepository
import com.danp.shop_app.data.repository.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val product: Product? = null,
    val quantity: Int = 1,
    val isLoading: Boolean = true,
    val error: String? = null,
    val isAddedToCartSuccessfully: Boolean = false
)

class ProductDetailViewModel(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    fun loadProduct(productId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val product = productRepository.getProductById(productId)
            if (product != null) {
                _uiState.value = _uiState.value.copy(
                    product = product,
                    isLoading = false,
                    quantity = if (product.stock > 0) 1 else 0
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Producto no encontrado"
                )
            }
        }
    }

    fun increaseQuantity() {
        val currentProduct = _uiState.value.product ?: return
        val currentQuantity = _uiState.value.quantity
        if (currentQuantity < currentProduct.stock) {
            _uiState.value = _uiState.value.copy(quantity = currentQuantity + 1)
        }
    }

    fun decreaseQuantity() {
        val currentQuantity = _uiState.value.quantity
        if (currentQuantity > 1) {
            _uiState.value = _uiState.value.copy(quantity = currentQuantity - 1)
        }
    }

    fun addToCart() {
        val currentProduct = _uiState.value.product ?: return
        val qty = _uiState.value.quantity
        if (qty > 0 && qty <= currentProduct.stock) {
            cartRepository.addProduct(currentProduct, qty)
            _uiState.value = _uiState.value.copy(isAddedToCartSuccessfully = true)
        }
    }

    fun resetAddedToCartStatus() {
        _uiState.value = _uiState.value.copy(isAddedToCartSuccessfully = false)
    }
}
