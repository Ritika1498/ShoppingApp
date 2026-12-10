package com.codeturtle.shoppingapp.features.products.getAllProducts.data.di

import com.codeturtle.shoppingapp.features.products.getAllProducts.data.network.GetAllProductsApi
import com.codeturtle.shoppingapp.features.products.getAllProducts.data.network.GetAllProductsApiImpl
import com.codeturtle.shoppingapp.features.products.getAllProducts.data.repository.GetAllProductsRepositoryImpl
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.repository.GetAllProductsRepository
import io.ktor.client.HttpClient
import org.koin.dsl.module

val getAllProductsDataModule = module {
    single<GetAllProductsApi> { GetAllProductsApiImpl(get<HttpClient>()) }
    single<GetAllProductsRepository> { GetAllProductsRepositoryImpl(get(), get()) }
}