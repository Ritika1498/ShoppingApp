package com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation

import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.model.cartItem

data class CartState(
    val isLoading: Boolean = false,
    val data: List<cartItem> = emptyList(),
    val errorMessage: String = ""
)