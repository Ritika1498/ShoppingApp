package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

import com.codeturtle.shoppingapp.features.products.new_product.domain.model.ProductsItem

data class CatalogState(
    val isLoading: Boolean = false,
    val data: List<ProductsItem> = emptyList(),
    val errorMessage: String = ""
)