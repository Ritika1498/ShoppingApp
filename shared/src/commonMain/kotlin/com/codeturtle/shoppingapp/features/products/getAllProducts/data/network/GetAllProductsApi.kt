package com.codeturtle.shoppingapp.features.products.getAllProducts.data.network

import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Products
interface GetAllProductsApi {
    suspend fun getAllProducts(): Products
}