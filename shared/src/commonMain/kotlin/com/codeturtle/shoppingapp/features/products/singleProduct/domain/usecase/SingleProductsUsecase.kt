package com.codeturtle.shoppingapp.features.products.singleProduct.domain.usecase

import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.model.ProductsItem
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.repository.SingleProductsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SingleProductsUseCase(
    private val repository: SingleProductsRepository
) {
    operator fun invoke(productId: Int): Flow<Resource<ProductsItem>> = flow {
        emit(Resource.Loading)

        try {
            emit(Resource.Success(repository.getProduct(productId)))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch products"))
        }
    }
}