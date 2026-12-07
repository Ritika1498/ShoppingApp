package com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase

import com.codeturtle.shoppingapp.common.utils.Resource
import com.codeturtle.shoppingapp.features.cart.add_cart.data.model.CartRequest
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.model.CartResponse
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.repository.PostCartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class PostCartUseCase(private val repository: PostCartRepository) {
    operator fun invoke(request: CartRequest): Flow<Resource<CartResponse>> = flow {
        emit(Resource.Loading)

        try {
            emit(Resource.Success(repository.postCart(request)))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to add item to cart"))
        }
    }
}