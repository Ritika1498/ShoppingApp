package com.codeturtle.shoppingapp.features.cart.get_all_carts.data.network

import com.codeturtle.shoppingapp.common.constants.CARTS
import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.model.cart
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.url

class GetAllCartsApiImpl(private val client: HttpClient) : GetAllCartApi {
    override suspend fun getAllCarts(): cart {
        val response = client.get {
            url(CARTS)
        }

        if (response.status.value !in 200..299) {
            error("Failed to fetch carts (HTTP ${response.status.value})")
        }

        return response.body()
    }
}