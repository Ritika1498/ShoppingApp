package com.codeturtle.shoppingapp.features.cart.get_all_carts.presentation

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val getAllCartsPresentationModule = module {
    viewModel { GetAllCartsViewModel(get(), get(), get(), get()) }
}
