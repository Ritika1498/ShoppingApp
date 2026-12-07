package com.codeturtle.shoppingapp.navigation

import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object ProductsRoute

@Serializable
data class ProductDetailsRoute(val productId: Int)

@Serializable
data object CartRoute