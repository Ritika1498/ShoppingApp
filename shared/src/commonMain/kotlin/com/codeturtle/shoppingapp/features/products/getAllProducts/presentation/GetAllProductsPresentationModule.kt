package com.codeturtle.shoppingapp.features.products.getAllProducts.presentation

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val getAllProductsPresentationModule = module {
    viewModel { GetAllProductsViewModel(get(), get(), get()) }
}
