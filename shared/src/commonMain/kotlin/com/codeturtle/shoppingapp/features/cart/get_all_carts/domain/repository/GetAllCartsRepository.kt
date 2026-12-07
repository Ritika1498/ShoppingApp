package com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.repository

import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.model.cart

interface GetAllCartsRepository {
    suspend fun getAllCarts(): cart
}