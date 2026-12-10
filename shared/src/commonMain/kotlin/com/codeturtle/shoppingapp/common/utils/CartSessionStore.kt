package com.codeturtle.shoppingapp.common.utils

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CartSessionItem(
    val productId: Int,
    val quantity: Int
)

class CartSessionStore {
    private val _items = MutableStateFlow<List<CartSessionItem>>(emptyList())
    val items: StateFlow<List<CartSessionItem>> = _items.asStateFlow()

    fun replace(items: List<CartSessionItem>) {
        _items.value = items
    }

    fun add(productId: Int, quantity: Int) {
        val existingItem = _items.value.firstOrNull { it.productId == productId }
        _items.value = if (existingItem == null) {
            _items.value + CartSessionItem(productId, quantity)
        } else {
            _items.value.map { item ->
                if (item.productId == productId) {
                    item.copy(quantity = item.quantity + quantity)
                } else {
                    item
                }
            }
        }
    }

    fun updateQuantity(productId: Int, quantity: Int) {
        _items.value = _items.value.mapNotNull { item ->
            when {
                item.productId != productId -> item
                quantity <= 0 -> null
                else -> item.copy(quantity = quantity)
            }
        }
    }

    fun remove(productId: Int) {
        _items.value = _items.value.filterNot { it.productId == productId }
    }

    fun clear() {
        _items.value = emptyList()
    }
}
