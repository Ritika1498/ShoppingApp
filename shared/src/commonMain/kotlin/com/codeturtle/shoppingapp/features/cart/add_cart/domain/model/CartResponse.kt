package com.codeturtle.shoppingapp.features.cart.add_cart.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class CartResponse(
    @SerialName("id")
    val cartId: Int
)