package com.codeturtle.shoppingapp.features.cart.add_cart.data.network

import com.codeturtle.shoppingapp.common.constants.CARTS
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.model.CartResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url

class CartPostApiImpl(private val client: HttpClient) : CartPostApi {
    override suspend fun postCart(request: CartRequest) : CartResponse {
        val response = client.post {
            url(CARTS)
            setBody(request)
        }

        if (response.status.value !in 200..299) {
            error("Cart Adding failed (HTTP ${response.status.value})")
        }

        return response.body()
    }
}