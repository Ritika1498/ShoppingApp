package com.codeturtle.shoppingapp.navigation

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val launchPresentationModule = module {
    viewModel { LaunchViewModel(get()) }
}
