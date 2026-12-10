package com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase

import com.codeturtle.shoppingapp.features.cart.add_cart.domain.model.LocalCartItem
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.repository.LocalCartRepository

class LocalCartUseCase(
    private val repository: LocalCartRepository
) {
    suspend fun getItems(userId: Int): List<LocalCartItem> = repository.getItems(userId)

    suspend fun getPendingItems(userId: Int): List<LocalCartItem> =
        repository.getPendingItems(userId)

    suspend fun addItem(userId: Int, productId: Int, quantity: Int) =
        repository.addItem(userId, productId, quantity)

    suspend fun setQuantity(userId: Int, productId: Int, quantity: Int) =
        repository.setQuantity(userId, productId, quantity)

    suspend fun removeItem(userId: Int, productId: Int) =
        repository.removeItem(userId, productId)

    suspend fun clear(userId: Int) = repository.clear(userId)

    suspend fun markSynced(userId: Int, productIds: List<Int>) =
        repository.markSynced(userId, productIds)
}
