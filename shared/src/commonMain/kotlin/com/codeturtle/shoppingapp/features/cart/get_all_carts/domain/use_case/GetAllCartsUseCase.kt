package com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.use_case

import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.model.cart
import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.repository.GetAllCartsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetAllCartsUseCase(
    private val repository: GetAllCartsRepository
) {
    operator fun invoke(): Flow<Resource<cart>> = flow {
        emit(Resource.Loading)

        try {
            emit(Resource.Success(repository.getAllCarts()))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to fetch carts"))
        }
    }
}