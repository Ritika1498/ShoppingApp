package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.ProductsItem

data class CatalogState(
    val isLoading: Boolean = false,
    val data: List<ProductsItem> = emptyList(),
    val errorMessage: String = ""
)