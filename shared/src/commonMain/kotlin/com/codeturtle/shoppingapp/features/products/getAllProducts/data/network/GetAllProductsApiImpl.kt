package com.codeturtle.shoppingapp.features.products.getAllProducts.data.network

import com.codeturtle.shoppingapp.common.constants.PRODUCTS
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Products
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.url

class GetAllProductsApiImpl(private val client: HttpClient) : GetAllProductsApi {
    override suspend fun getAllProducts(): Products {
        val response = client.get {
            url(PRODUCTS){

            }
        }

        if (response.status.value !in 200..299) {
            error("Failed to fetch products (HTTP ${response.status.value})")
        }

        return response.body()
    }
}