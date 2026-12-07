package com.codeturtle.shoppingapp.features.cart.get_all_carts.data.network

import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.model.cart


interface GetAllCartApi {
    suspend fun getAllCarts(): cart
}