package com.codeturtle.shoppingapp.features.products.singleProduct.presentation

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val singleProductPresentationModule = module {
    viewModel { SingleProductViewModel(get(), get(), get()) }
}
