package com.codeturtle.shoppingapp.features.cart.add_cart.domain.di

import com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase.LocalCartUseCase
import com.codeturtle.shoppingapp.features.cart.add_cart.domain.usecase.PostCartUseCase
import org.koin.dsl.module

val postCartDomainModule = module {
    factory { PostCartUseCase(get()) }
    factory { LocalCartUseCase(get()) }
}