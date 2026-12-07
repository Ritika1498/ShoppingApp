package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.common.utils.CartSessionStore
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartProductRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase.PostCartUseCase
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case.GetAllProductsUseCase
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GetAllProductsViewModel(
    private val getAllProductsUseCase: GetAllProductsUseCase,
    private val postCartUseCase: PostCartUseCase,
    private val cartSessionStore: CartSessionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState

    private val _catalogState = mutableStateOf(CatalogState())
    val catalogState: State<CatalogState> = _catalogState

    init {
        viewModelScope.launch {
            cartSessionStore.items.collect { items ->
                _uiState.value = _uiState.value.copy(
                    addedToCartProductIds = items.mapTo(mutableSetOf()) { it.productId },
                    cartItemCount = items.sumOf { it.quantity }
                )
            }
        }
    }

    fun onEvent(event: CatalogEvent) {
        when (event) {
            CatalogEvent.LoadProducts,
            CatalogEvent.RefreshProducts,
            CatalogEvent.Retry -> loadProducts()

            is CatalogEvent.SelectCategory -> {
                _uiState.value = _uiState.value.copy(selectedCategory = event.category)
                updateFilteredProducts()
            }

            is CatalogEvent.SearchQueryChanged -> {
                _uiState.value = _uiState.value.copy(searchQuery = event.query)
                updateFilteredProducts()
            }

            CatalogEvent.ClearSearch -> {
                _uiState.value = _uiState.value.copy(searchQuery = "")
                updateFilteredProducts()
            }

            is CatalogEvent.AddToCartClicked -> addToCart(event.productId, event.userId)
            CatalogEvent.ClearAddToCartError ->
                _uiState.value = _uiState.value.copy(addToCartError = null)

            is CatalogEvent.ProductClicked,
            is CatalogEvent.ToggleFavorite -> Unit
        }
    }

    private fun addToCart(productId: Int, userId: Int) {
        val currentState = _uiState.value
        if (productId in currentState.addedToCartProductIds ||
            productId in currentState.addingToCartProductIds
        ) {
            return
        }

        _uiState.value = currentState.copy(
            addingToCartProductIds = currentState.addingToCartProductIds + productId,
            addToCartError = null
        )

        viewModelScope.launch {
            val request = CartRequest(
                userId = userId,
                products = listOf(CartProductRequest(productId = productId, quantity = 1))
            )
            postCartUseCase(request).collect { result ->
                when (result) {
                    Resource.Loading -> Unit
                    is Resource.Success -> cartSessionStore.add(productId, 1)
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(
                            addingToCartProductIds = _uiState.value.addingToCartProductIds - productId,
                            addToCartError = result.errorMessage ?: "Failed to add item to cart"
                        )
                    }
                }
            }
            _uiState.value = _uiState.value.copy(
                addingToCartProductIds = _uiState.value.addingToCartProductIds - productId
            )
        }
    }

    private fun loadProducts() {
        if (_catalogState.value.isLoading) return

        viewModelScope.launch {
            getAllProductsUseCase().collect { result ->
                when (result) {
                    Resource.Loading -> {
                        _catalogState.value = _catalogState.value.copy(
                            isLoading = true,
                            errorMessage = ""
                        )
                    }

                    is Resource.Error -> {
                        _catalogState.value = _catalogState.value.copy(
                            isLoading = false,
                            errorMessage = result.errorMessage ?: "Failed to fetch products"
                        )
                    }

                    is Resource.Success -> {
                        val products = result.data.orEmpty()
                        _catalogState.value = CatalogState(
                            isLoading = false,
                            data = products
                        )
                        _uiState.value = _uiState.value.copy(
                            products = products,
                            categories = products.map(ProductsItem::category).distinct().sorted()
                        )
                        updateFilteredProducts()
                    }
                }
            }
        }
    }

    private fun updateFilteredProducts() {
        val currentState = _uiState.value
        val query = currentState.searchQuery.trim()

        val filteredProducts = currentState.products.filter { product ->
            val matchesCategory = currentState.selectedCategory == null ||
                product.category == currentState.selectedCategory
            val matchesQuery = query.isEmpty() ||
                product.title.contains(query, ignoreCase = true) ||
                product.description.contains(query, ignoreCase = true) ||
                product.category.contains(query, ignoreCase = true)

            matchesCategory && matchesQuery
        }

        _uiState.value = currentState.copy(filteredProducts = filteredProducts)
    }
}
