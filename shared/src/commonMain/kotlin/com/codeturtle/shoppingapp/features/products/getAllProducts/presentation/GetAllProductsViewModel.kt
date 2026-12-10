package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.common.utils.CartSessionStore
import com.codeturtle.shoppingapp.common.utils.CartSessionItem
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase.LocalCartUseCase
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case.GetAllProductsUseCase
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GetAllProductsViewModel(
    private val getAllProductsUseCase: GetAllProductsUseCase,
    private val cartSessionStore: CartSessionStore,
    private val localCartUseCase: LocalCartUseCase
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
            is CatalogEvent.LoadCart -> loadCart(event.userId)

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
            try {
                localCartUseCase.addItem(userId, productId, 1)
                cartSessionStore.add(productId, 1)
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    addToCartError = exception.message ?: "Failed to save item to cart"
                )
            } finally {
                _uiState.value = _uiState.value.copy(
                    addingToCartProductIds = _uiState.value.addingToCartProductIds - productId
                )
            }
        }
    }

    private fun loadCart(userId: Int) {
        viewModelScope.launch {
            try {
                val items = localCartUseCase.getItems(userId)
                cartSessionStore.replace(
                    items.map { CartSessionItem(it.productId, it.quantity) }
                )
            } catch (exception: kotlinx.coroutines.CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    addToCartError = exception.message ?: "Failed to load saved cart"
                )
            }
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
