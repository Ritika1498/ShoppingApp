package com.codeturtle.shoppingapp.features.cart.add_cart.data.repository

import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.data.network.CartPostApi
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.model.CartResponse
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.repository.PostCartRepository

class PostCartRepositoryImpl(private val postCartApi: CartPostApi) : PostCartRepository {

    override suspend fun postCart(cartRequest: CartRequest): CartResponse {
        return postCartApi.postCart(cartRequest)
    }
}