package com.codeturtle.shoppingapp.authentication.login.presentation

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val loginPresentationModule = module {
    viewModel { LoginViewModel(get()) }
}
