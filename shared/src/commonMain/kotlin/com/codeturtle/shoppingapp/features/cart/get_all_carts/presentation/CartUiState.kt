package com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation

data class CartUiState(
    val items: List<CartLineUi> = emptyList()
) {
    val subtotal: Double?
        get() = if (items.any { it.price == null }) null
        else items.sumOf { (it.price ?: 0.0) * it.quantity }

    val totalQuantity: Int
        get() = items.sumOf(CartLineUi::quantity)

    val total: Double?
        get() = subtotal
}

data class CartLineUi(
    val cartId: Int,
    val userId: Int,
    val productId: Int,
    val title: String,
    val category: String,
    val price: Double?,
    val quantity: Int
)