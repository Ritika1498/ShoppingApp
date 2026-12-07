package com.codeturtle.shoppingapp.features.products.singleProduct.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeturtle.shoppingapp.common.utils.CartSessionStore
import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartProductRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase.PostCartUseCase
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.usecase.SingleProductsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SingleProductViewModel(
    private val singleProductsUseCase: SingleProductsUseCase,
    private val postCartUseCase: PostCartUseCase,
    private val cartSessionStore: CartSessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(SingleProductUiState())
    val uiState: StateFlow<SingleProductUiState> = _uiState

    private val _productState = mutableStateOf(SingleProductState())
    val productState: State<SingleProductState> = _productState

    private var currentProductId: Int? = null
    private var loadJob: Job? = null

    fun onEvent(event: SingleProductEvent) {
        when (event) {
            is SingleProductEvent.LoadProduct -> loadProduct(event.productId)
            SingleProductEvent.Retry -> currentProductId?.let(::loadProduct)
            SingleProductEvent.IncrementQuantity ->
                _uiState.value = _uiState.value.copy(quantity = _uiState.value.quantity + 1)

            SingleProductEvent.DecrementQuantity ->
                _uiState.value = _uiState.value.copy(
                    quantity = (_uiState.value.quantity - 1).coerceAtLeast(1)
                )

            SingleProductEvent.ToggleFavorite ->
                _uiState.value = _uiState.value.copy(isFavorite = !_uiState.value.isFavorite)

            is SingleProductEvent.AddToCart -> addToCart(event.userId)
            SingleProductEvent.ClearAddToCartResult ->
                _uiState.value = _uiState.value.copy(
                    addedToCart = false,
                    addToCartError = null
                )

            SingleProductEvent.BackClicked -> Unit
        }
    }

    private fun addToCart(userId: Int) {
        val product = _productState.value.data ?: return
        if (_uiState.value.isAddingToCart) return

        val quantity = _uiState.value.quantity
        _uiState.value = _uiState.value.copy(
            isAddingToCart = true,
            addedToCart = false,
            addToCartError = null
        )

        viewModelScope.launch {
            val request = CartRequest(
                userId = userId,
                products = listOf(
                    CartProductRequest(
                        productId = product.id,
                        quantity = quantity
                    )
                )
            )
            postCartUseCase(request).collect { result ->
                when (result) {
                    Resource.Loading -> Unit
                    is Resource.Success -> {
                        cartSessionStore.add(product.id, quantity)
                        _uiState.value = _uiState.value.copy(addedToCart = true)
                    }

                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            addToCartError = result.errorMessage ?: "Failed to add item to cart"
                        )
                    }
                }
            }
            _uiState.value = _uiState.value.copy(isAddingToCart = false)
        }
    }

    private fun loadProduct(productId: Int) {
        if (currentProductId != productId) {
            _uiState.value = SingleProductUiState()
        }
        currentProductId = productId
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            singleProductsUseCase(productId).collect { result ->
                when (result) {
                    Resource.Loading -> {
                        _productState.value = _productState.value.copy(
                            isLoading = true,
                            data = null,
                            errorMessage = ""
                        )
                    }

                    is Resource.Error -> {
                        _productState.value = _productState.value.copy(
                            isLoading = false,
                            data = null,
                            errorMessage = result.errorMessage ?: "Failed to fetch product details"
                        )
                    }

                    is Resource.Success -> {
                        _productState.value = _productState.value.copy(
                            isLoading = false,
                            data = result.data,
                            errorMessage = ""
                        )
                    }
                }
            }
        }
    }
}
