package com.codeturtle.shoppingapp.features.products.singleProduct.data.di

import com.codeturtle.shoppingapp.features.products.singleProduct.data.repository.SingleProductsRepositoryImpl
import com.codeturtle.shoppingapp.features.products.singleProduct.domain.repository.SingleProductsRepository
import org.koin.dsl.module

val singleProductsModule = module {
    single<SingleProductsRepository> { SingleProductsRepositoryImpl(get()) }
}