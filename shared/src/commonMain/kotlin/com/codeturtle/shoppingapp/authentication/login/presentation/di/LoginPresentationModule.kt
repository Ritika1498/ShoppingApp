package com.codeturtle.shoppingapp.authentication.login.presentation.di

import com.codeturtle.shoppingapp.authentication.login.presentation.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val loginPresentationModule = module {
    viewModel { LoginViewModel(get(), get()) }
}
