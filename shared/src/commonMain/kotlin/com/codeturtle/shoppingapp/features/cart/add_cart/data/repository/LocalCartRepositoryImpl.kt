package com.codeturtle.shoppingapp.features.cart.add_cart.data.repository

import com.codeturtle.shoppingapp.db.ShoppingDatabase
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.model.LocalCartItem
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.repository.LocalCartRepository

class LocalCartRepositoryImpl(
    private val database: ShoppingDatabase
) : LocalCartRepository {
    override suspend fun getItems(userId: Int): List<LocalCartItem> =
        database.cartsQueries.selectCartItems(userId.toLong()).executeAsList().map { row ->
            row.toDomain()
        }

    override suspend fun getPendingItems(userId: Int): List<LocalCartItem> =
        database.cartsQueries.selectPendingCartItems(userId.toLong()).executeAsList().map { row ->
            row.toDomain()
        }

    override suspend fun addItem(userId: Int, productId: Int, quantity: Int) {
        require(quantity > 0) { "Cart quantity must be greater than zero" }
        database.transaction {
            val existingQuantity = database.cartsQueries
                .selectCartItems(userId.toLong())
                .executeAsList()
                .firstOrNull { it.productId == productId.toLong() }
                ?.quantity ?: 0L
            database.cartsQueries.insertOrReplaceCartItem(
                userId = userId.toLong(),
                productId = productId.toLong(),
                quantity = existingQuantity + quantity
            )
        }
    }

    override suspend fun setQuantity(userId: Int, productId: Int, quantity: Int) {
        require(quantity > 0) { "Cart quantity must be greater than zero" }
        database.cartsQueries.setCartItemQuantity(
            quantity = quantity.toLong(),
            userId = userId.toLong(),
            productId = productId.toLong()
        )
    }

    override suspend fun removeItem(userId: Int, productId: Int) {
        database.cartsQueries.deleteCartItem(userId.toLong(), productId.toLong())
    }

    override suspend fun clear(userId: Int) {
        database.cartsQueries.clearCartItems(userId.toLong())
    }

    override suspend fun markSynced(userId: Int, productIds: List<Int>) {
        database.transaction {
            productIds.forEach { productId ->
                database.cartsQueries.markCartItemSynced(
                    userId = userId.toLong(),
                    productId = productId.toLong()
                )
            }
        }
    }

    private fun com.codeturtle.shoppingapp.db.LocalCartItem.toDomain() = LocalCartItem(
        userId = userId.toInt(),
        productId = productId.toInt(),
        quantity = quantity.toInt(),
        isPending = isPending != 0L
    )
}
