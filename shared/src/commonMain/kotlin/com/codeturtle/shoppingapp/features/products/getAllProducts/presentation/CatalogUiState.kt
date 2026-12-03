package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem

data class CatalogUiState(
    val products: List<ProductsItem> = emptyList(),
    val filteredProducts: List<ProductsItem> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val searchQuery: String = "")