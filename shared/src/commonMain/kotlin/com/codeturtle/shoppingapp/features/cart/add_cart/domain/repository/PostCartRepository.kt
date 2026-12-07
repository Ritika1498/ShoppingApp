package com.codeturtle.shoppingapp.features.cart.add_cart.domain.repository

import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.authentication.login.domain.model.LoginResponse
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.model.CartResponse

interface PostCartRepository {

    suspend fun postCart(cartRequest: CartRequest): CartResponse
}