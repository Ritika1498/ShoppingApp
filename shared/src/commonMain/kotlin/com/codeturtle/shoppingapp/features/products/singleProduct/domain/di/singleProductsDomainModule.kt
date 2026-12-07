package com.codeturtle.shoppingapp.features.products.singleProduct.domain.di

import com.codeturtle.shoppingapp.features.products.singleProduct.domain.usecase.SingleProductsUseCase
import org.koin.dsl.module

val singleProductsDomainModule = module {
    factory { SingleProductsUseCase(get()) }
}