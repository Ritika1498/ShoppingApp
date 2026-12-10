package com.codeturtle.shoppingapp.features.products.getAllProducts.domain.repository

import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Products

interface GetAllProductsRepository {
    suspend fun getAllProducts(): Products
    suspend fun syncProducts(): Products
}