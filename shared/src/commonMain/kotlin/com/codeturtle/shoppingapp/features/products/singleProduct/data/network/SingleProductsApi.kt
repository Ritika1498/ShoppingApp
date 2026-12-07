package com.codeturtle.shoppingapp.features.products.singleProduct.data.network

import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.ProductsItem

interface SingleProductsApi {
    suspend fun getSingleProduct(id: Int): ProductsItem
}