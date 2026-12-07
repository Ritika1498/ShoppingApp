package com.codeturtle.shoppingapp.features.products.singleProduct.data.network

import com.codeturtle.shoppingapp.common.constants.PRODUCTS
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.ProductsItem
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.url

class SingleProductsApiImpl(private val client: HttpClient) : SingleProductsApi {
    override suspend fun getSingleProduct(id: Int): ProductsItem {
        val response = client.get {
            url("$PRODUCTS/$id")
        }

        if (response.status.value !in 200..299) {
            error("Failed to fetch product details (HTTP ${response.status.value})")
        }

        return response.body()
    }
}