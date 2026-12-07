package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem

data class CatalogUiState(
    val products: List<ProductsItem> = emptyList(),
    val filteredProducts: List<ProductsItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val addedToCartProductIds: Set<Int> = emptySet(),
    val addingToCartProductIds: Set<Int> = emptySet(),
    val cartItemCount: Int = 0,
    val addToCartError: String? = null
)