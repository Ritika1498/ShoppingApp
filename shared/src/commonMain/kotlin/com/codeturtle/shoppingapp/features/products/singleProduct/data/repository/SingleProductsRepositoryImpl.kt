package com.codeturtle.shoppingapp.features.products.singleProduct.data.repository

import com.codeturtle.shoppingapp.features.products.singleProduct.data.network.SingleProductsApi
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.ProductsItem
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.repository.SingleProductsRepository

class SingleProductsRepositoryImpl(
    private val singleProductsApi: SingleProductsApi
) : SingleProductsRepository {
    override suspend fun getProduct(id: Int): ProductsItem =
        singleProductsApi.getSingleProduct(id)
}