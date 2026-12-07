package com.codeturtle.shoppingapp.features.cart.add_cart.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CartRequest(
    val userId: Int,
    val products: List<CartProductRequest>
)

@Serializable
data class CartProductRequest(
    val productId: Int,
    val quantity: Int
)