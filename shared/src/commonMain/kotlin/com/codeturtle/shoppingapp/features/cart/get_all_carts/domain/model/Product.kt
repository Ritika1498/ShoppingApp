package com.codeturtle.shoppingapp.features.cart.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val productId: Int,
    val quantity: Int
)