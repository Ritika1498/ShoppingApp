package com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeturtle.shoppingapp.common.utils.CartSessionItem
import com.codeturtle.shoppingapp.common.utils.CartSessionStore
import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartProductRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase.LocalCartUseCase
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase.PostCartUseCase
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case.GetAllProductsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GetAllCartsViewModel(
    private val cartSessionStore: CartSessionStore,
    private val getAllProductsUseCase: GetAllProductsUseCase,
    private val localCartUseCase: LocalCartUseCase,
    private val postCartUseCase: PostCartUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState

    private val _cartState = MutableStateFlow(CartState())
    val cartState: StateFlow<CartState> = _cartState

    private var productsById: Map<Int, ProductsItem> = emptyMap()
    private var currentUserId = 1

    fun onEvent(event: CartEvent) {
        when (event) {
            is CartEvent.LoadCart -> {
                currentUserId = event.userId
                loadCart(event.userId)
            }
            CartEvent.RefreshCart,
            CartEvent.Retry -> loadCart(currentUserId)
            is CartEvent.IncrementQuantity ->
                updateQuantity(event.productId.toInt(), 1)
            is CartEvent.DecrementQuantity ->
                updateQuantity(event.productId.toInt(), -1)
            is CartEvent.RemoveItem ->
                removeItem(event.productId.toInt())
            CartEvent.ClearCart -> clearCart()
            is CartEvent.ProductClicked,
            CartEvent.ContinueShoppingClicked,
            CartEvent.CheckoutClicked -> Unit
        }
    }

    private fun loadCart(userId: Int) {
        if (_cartState.value.isLoading) return

        viewModelScope.launch {
            _cartState.value = CartState(isLoading = true)
            var errorMessage = ""

            try {
                val localItems = localCartUseCase.getItems(userId)
                cartSessionStore.replace(
                    localItems.map { CartSessionItem(it.productId, it.quantity) }
                )

                getAllProductsUseCase().collect { result ->
                    when (result) {
                        Resource.Loading -> Unit
                        is Resource.Error -> errorMessage =
                            result.errorMessage ?: "Unable to load cached products"
                        is Resource.Success -> {
                            productsById = result.data.orEmpty().associateBy(ProductsItem::id)
                        }
                    }
                }

                val pendingItems = localCartUseCase.getPendingItems(userId)
                if (pendingItems.isNotEmpty()) {
                    postCartUseCase(
                        CartRequest(
                            userId = userId,
                            products = pendingItems.map { item ->
                                CartProductRequest(
                                    productId = item.productId,
                                    quantity = item.quantity
                                )
                            }
                        )
                    ).collect { result ->
                        when (result) {
                            Resource.Loading -> Unit
                            is Resource.Error -> errorMessage = result.errorMessage
                                ?: "Unable to send saved cart to the server"
                            is Resource.Success -> localCartUseCase.markSynced(
                                userId = userId,
                                productIds = pendingItems.map { it.productId }
                            )
                        }
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "Unable to load saved cart"
            } finally {
                _cartState.value = CartState(errorMessage = errorMessage)
                refreshCartItems()
            }
        }
    }

    private fun refreshCartItems() {
        _uiState.value = CartUiState(
            items = cartSessionStore.items.value.map { cartItem ->
                val product = productsById[cartItem.productId]
                CartLineUi(
                    cartId = 0,
                    userId = currentUserId,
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
        val newQuantity = (existingQuantity + delta).coerceAtLeast(1)

        viewModelScope.launch {
            try {
                localCartUseCase.setQuantity(currentUserId, productId, newQuantity)
                cartSessionStore.updateQuantity(productId, newQuantity)
                refreshCartItems()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _cartState.value = _cartState.value.copy(
                    errorMessage = exception.message ?: "Unable to update saved cart"
                )
            }
        }
    }

    private fun removeItem(productId: Int) {
        viewModelScope.launch {
            try {
                localCartUseCase.removeItem(currentUserId, productId)
                cartSessionStore.remove(productId)
                refreshCartItems()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _cartState.value = _cartState.value.copy(
                    errorMessage = exception.message ?: "Unable to remove saved cart item"
                )
            }
        }
    }

    private fun clearCart() {
        viewModelScope.launch {
            try {
                localCartUseCase.clear(currentUserId)
                cartSessionStore.clear()
                refreshCartItems()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _cartState.value = _cartState.value.copy(
                    errorMessage = exception.message ?: "Unable to clear saved cart"
                )
            }
        }
    }
}
