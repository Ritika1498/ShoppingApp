package com.codeturtle.shoppingapp.features.products.singleProduct.presentation

sealed interface SingleProductEvent {
    data class LoadProduct(val productId: Int) : SingleProductEvent
    data object Retry : SingleProductEvent

    data object IncrementQuantity : SingleProductEvent
    data object DecrementQuantity : SingleProductEvent
    data object ToggleFavorite : SingleProductEvent
    data class AddToCart(val userId: Int) : SingleProductEvent
    data object ClearAddToCartResult : SingleProductEvent

    data object BackClicked : SingleProductEvent
}