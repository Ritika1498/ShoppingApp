package com.codeturtle.shoppingapp.features.products.singleProduct.presentation

data class SingleProductUiState(
    val quantity: Int = 1,
    val isFavorite: Boolean = false,
    val isAddingToCart: Boolean = false,
    val addedToCart: Boolean = false,
    val addToCartError: String? = null
)