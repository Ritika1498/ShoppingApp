package com.codeturtle.shoppingapp.features.cart.domain.model

data class cartItem(
    val __v: Int,
    val date: String,
    val id: Int,
    val products: List<Product>,
    val userId: Int
)