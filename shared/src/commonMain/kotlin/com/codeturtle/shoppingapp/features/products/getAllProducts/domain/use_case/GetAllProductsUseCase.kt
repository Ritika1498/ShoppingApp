package com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case

import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.model.Products
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.repository.GetAllProductsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetAllProductsUseCase(
    private val repository: GetAllProductsRepository
) {
    operator fun invoke(): Flow<Resource<Products>> = flow {
        emit(Resource.Loading)

        try {
            emit(Resource.Success(repository.getAllProducts()))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch products"))
        }
    }
}