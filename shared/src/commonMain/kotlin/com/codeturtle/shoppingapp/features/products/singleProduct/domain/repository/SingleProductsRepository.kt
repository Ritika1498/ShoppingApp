package com.codeturtle.shoppingapp.features.products.singleProduct.domain.repository

import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.ProductsItem

interface SingleProductsRepository {
    suspend fun getProduct(id: Int): ProductsItem
}