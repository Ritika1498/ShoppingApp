package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem

sealed interface CatalogEvent {
    // Data loading & refresh
    data object LoadProducts : CatalogEvent
    data class LoadCart(val userId: Int) : CatalogEvent
    data object RefreshProducts : CatalogEvent
    data object Retry : CatalogEvent

    data class SelectCategory(val category: String?) : CatalogEvent
    data class SearchQueryChanged(val query: String) : CatalogEvent
    data object ClearSearch : CatalogEvent

    data class ProductClicked(val productId: Long) : CatalogEvent
    data class AddToCartClicked(val productId: Int, val userId: Int) : CatalogEvent
    data object ClearAddToCartError : CatalogEvent
    data class ToggleFavorite(val productId: Long) : CatalogEvent
}