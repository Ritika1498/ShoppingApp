package com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case

import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Products
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.repository.GetAllProductsRepository

class SyncAllProductsUseCase(
    private val repository: GetAllProductsRepository
) {
    suspend operator fun invoke(): Products = repository.syncProducts()
}
