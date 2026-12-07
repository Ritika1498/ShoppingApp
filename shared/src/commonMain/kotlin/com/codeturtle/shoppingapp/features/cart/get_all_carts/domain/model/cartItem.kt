package com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.model

import com.codeturtle.shoppingapp.features.cart.domain.model.Product
import kotlinx.serialization.Serializable

@Serializable
data class cartItem(
    val __v: Int,
    val date: String,
    val id: Int,
    val products: List<Product>,
    val userId: Int
)