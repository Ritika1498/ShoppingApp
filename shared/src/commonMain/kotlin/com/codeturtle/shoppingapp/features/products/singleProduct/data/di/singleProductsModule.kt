package com.codeturtle.shoppingapp.features.products.singleProduct.data.di

import com.codeturtle.shoppingapp.features.products.singleProduct.data.repository.SingleProductsRepositoryImpl
import com.codeturtle.shoppingapp.features.products.singleProduct.data.network.SingleProductsApi
import com.codeturtle.shoppingapp.features.products.singleProduct.data.network.SingleProductsApiImpl
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.repository.SingleProductsRepository
import io.ktor.client.HttpClient
import org.koin.dsl.module

val singleProductsModule = module {
    single<SingleProductsApi> { SingleProductsApiImpl(get<HttpClient>()) }
    single<SingleProductsRepository> { SingleProductsRepositoryImpl(get()) }
}