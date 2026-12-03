package com.codeturtle.shoppingapp.features.products.singleProduct.domain.model

import kotlinx.serialization.Serializable

@Serializable

data class Rating(
    val count: Int,
    val rate: Double
)