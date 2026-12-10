package com.codeturtle.shoppingapp.features.cart.add_cart.data.di

import com.codeturtle.shoppingapp.features.cart.add_cart.data.network.CartPostApi
import com.codeturtle.shoppingapp.features.cart.add_cart.data.network.CartPostApiImpl
import com.codeturtle.shoppingapp.features.cart.add_cart.data.repository.PostCartRepositoryImpl
import com.codeturtle.shoppingapp.features.cart.add_cart.data.repository.LocalCartRepositoryImpl
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.repository.LocalCartRepository
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.repository.PostCartRepository
import io.ktor.client.HttpClient
import org.koin.dsl.module

val postCartDataModule = module {
    single<CartPostApi> { CartPostApiImpl(get<HttpClient>()) }
    single<PostCartRepository> { PostCartRepositoryImpl(get()) }
    single<LocalCartRepository> { LocalCartRepositoryImpl(get()) }
}