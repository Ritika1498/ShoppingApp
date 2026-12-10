package com.codeturtle.shoppingapp.features.products.getAllProducts.domain.di

import com.codeturtle.shoppingapp.authentication.login.domain.usecase.LoginUseCase
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case.GetAllProductsUseCase
import com.codeturtle.shoppingapp.features.products.getAllProducts.domain.use_case.SyncAllProductsUseCase
import org.koin.dsl.module

val getAllProductsDomainModule = module {
    factory { GetAllProductsUseCase(get()) }
    factory { SyncAllProductsUseCase(get()) }
}