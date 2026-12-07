package com.codeturtle.shoppingapp.features.products.singleProduct.presentation

import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.ProductsItem

data class SingleProductState(
    val isLoading: Boolean = false,
    val data: ProductsItem? = null,
    val errorMessage: String = ""
)