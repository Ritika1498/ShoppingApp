package com.codeturtle.shoppingapp.features.products.singleProduct.data.network

import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Products

interface ProductsApi {

    suspend fun getAllProducts(request: LoginRequest): Products
}