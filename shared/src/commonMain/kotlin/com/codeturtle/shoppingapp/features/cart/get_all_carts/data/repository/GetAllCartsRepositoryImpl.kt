package com.codeturtle.shoppingapp.features.cart.get_all_carts.data.repository

import com.codeturtle.shoppingapp.features.cart.get_all_carts.data.network.GetAllCartApi
import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.model.cart
import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.repository.GetAllCartsRepository

class GetAllCartsRepositoryImpl(
    private val getAllCartApi: GetAllCartApi
) : GetAllCartsRepository {
    override suspend fun getAllCarts(): cart =
        getAllCartApi.getAllCarts()
}