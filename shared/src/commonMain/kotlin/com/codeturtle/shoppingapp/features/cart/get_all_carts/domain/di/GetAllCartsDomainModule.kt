package com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.di

import com.codeturtle.shoppingapp.features.cart.get_all_carts.domain.use_case.GetAllCartsUseCase
import org.koin.dsl.module
import kotlin.coroutines.EmptyCoroutineContext.get

val getAllCartsDomainModule = module {
    factory { GetAllCartsUseCase(get()) }
}