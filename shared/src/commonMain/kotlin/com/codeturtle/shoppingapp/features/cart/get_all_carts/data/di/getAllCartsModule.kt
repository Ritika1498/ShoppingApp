package com.codeturtle.shoppingapp.features.cart.get_all_carts.data.di

import com.codeturtle.shoppingapp.features.cart.get_all_carts.data.network.GetAllCartApi
import com.codeturtle.shoppingapp.features.cart.get_all_carts.data.network.GetAllCartsApiImpl
import com.codeturtle.shoppingapp.features.cart.get_all_carts.data.repository.GetAllCartsRepositoryImpl
import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.repository.GetAllCartsRepository
import io.ktor.client.HttpClient
import org.koin.dsl.module

val getAllCartsDataModule = module {
    single<GetAllCartApi> { GetAllCartsApiImpl(get<HttpClient>()) }
    single<GetAllCartsRepository> { GetAllCartsRepositoryImpl(get()) }
}