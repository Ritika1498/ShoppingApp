package com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation

sealed interface CartEvent {
    // Fetching
    data class LoadCart(val userId: Int) : CartEvent
    data object RefreshCart : CartEvent
    data object Retry : CartEvent

    // Item mutations
    data class IncrementQuantity(val cartId: Long, val productId: Long) : CartEvent
    data class DecrementQuantity(val cartId: Long, val productId: Long) : CartEvent
    data class RemoveItem(val cartId: Long, val productId: Long) : CartEvent
    data object ClearCart : CartEvent

    // Navigation & Checkout
    data class ProductClicked(val productId: Long) : CartEvent
    data object ContinueShoppingClicked : CartEvent
    data object CheckoutClicked : CartEvent
}