package com.codeturtle.shoppingapp.features.products.getAllProducts.data.repository

import com.codeturtle.shoppingapp.features.products.getAllProducts.data.network.GetAllProductsApi
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Products
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.repository.GetAllProductsRepository

class GetAllProductsRepositoryImpl(
    private val getAllProductsApi: GetAllProductsApi
) : GetAllProductsRepository {
    override suspend fun getAllProducts(): Products =
        getAllProductsApi.getAllProducts()
}