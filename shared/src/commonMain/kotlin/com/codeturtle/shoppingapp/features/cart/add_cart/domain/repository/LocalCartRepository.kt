package com.codeturtle.shoppingapp.features.cart.add_cart.domain.repository

import com.codeturtle.shoppingapp.features.cart.add_cart.domain.model.LocalCartItem

interface LocalCartRepository {
    suspend fun getItems(userId: Int): List<LocalCartItem>
    suspend fun getPendingItems(userId: Int): List<LocalCartItem>
    suspend fun addItem(userId: Int, productId: Int, quantity: Int)
    suspend fun setQuantity(userId: Int, productId: Int, quantity: Int)
    suspend fun removeItem(userId: Int, productId: Int)
    suspend fun clear(userId: Int)
    suspend fun markSynced(userId: Int, productIds: List<Int>)
}
