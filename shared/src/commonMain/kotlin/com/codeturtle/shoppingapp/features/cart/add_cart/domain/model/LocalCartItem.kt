package com.codeturtle.shoppingapp.features.cart.add_cart.domain.model

data class LocalCartItem(
    val userId: Int,
    val productId: Int,
    val quantity: Int,
    val isPending: Boolean
)
