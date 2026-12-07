package com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeturtle.shoppingapp.common.utils.CartSessionStore
import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case.GetAllProductsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GetAllCartsViewModel(
    private val cartSessionStore: CartSessionStore,
    private val getAllProductsUseCase: GetAllProductsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState

    private val _cartState = MutableStateFlow(CartState())
    val cartState: StateFlow<CartState> = _cartState

    private var productsById: Map<Int, ProductsItem> = emptyMap()

    fun onEvent(event: CartEvent) {
        when (event) {
            CartEvent.LoadCart,
            CartEvent.RefreshCart,
            CartEvent.Retry -> loadProducts()
            is CartEvent.IncrementQuantity ->
                updateQuantity(event.productId.toInt(), 1)
            is CartEvent.DecrementQuantity ->
                updateQuantity(event.productId.toInt(), -1)
            is CartEvent.RemoveItem ->
                removeItem(event.productId.toInt())
            CartEvent.ClearCart -> {
                cartSessionStore.clear()
                refreshCartItems()
            }
            is CartEvent.ProductClicked,
            CartEvent.ContinueShoppingClicked,
            CartEvent.CheckoutClicked -> Unit
        }
    }

    private fun loadProducts() {
        if (_cartState.value.isLoading) return

        viewModelScope.launch {
            getAllProductsUseCase().collect { result ->
                when (result) {
                    Resource.Loading -> {
                        _cartState.value = _cartState.value.copy(
                            isLoading = true,
                            errorMessage = ""
                        )
                    }

                    is Resource.Error -> {
                        _cartState.value = _cartState.value.copy(
                            isLoading = false,
                            errorMessage = result.errorMessage ?: "Failed to load cart products"
                        )
                        refreshCartItems()
                    }

                    is Resource.Success -> {
                        productsById = result.data.orEmpty().associateBy(ProductsItem::id)
                        _cartState.value = CartState()
                        refreshCartItems()
                    }
                }
            }
        }
    }

    private fun refreshCartItems() {
        _uiState.value = CartUiState(
            items = cartSessionStore.items.value.map { cartItem ->
                val product = productsById[cartItem.productId]
                CartLineUi(
                    cartId = 0,
                    userId = 0,
                    productId = cartItem.productId,
                    title = product?.title ?: "Product #${cartItem.productId}",
                    category = product?.category ?: "Product",
                    price = product?.price,
                    quantity = cartItem.quantity
                )
            }
        )
    }

    private fun updateQuantity(productId: Int, delta: Int) {
        val existingQuantity = cartSessionStore.items.value
            .firstOrNull { it.productId == productId }
            ?.quantity ?: return
        cartSessionStore.updateQuantity(
            productId = productId,
            quantity = (existingQuantity + delta).coerceAtLeast(1)
        )
        refreshCartItems()
    }

    private fun removeItem(productId: Int) {
        cartSessionStore.remove(productId)
        refreshCartItems()
    }
}
