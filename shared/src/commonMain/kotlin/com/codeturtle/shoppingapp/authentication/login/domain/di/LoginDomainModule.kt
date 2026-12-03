package com.codeturtle.shoppingapp.authentication.login.domain.di

import com.codeturtle.shoppingapp.authentication.login.domain.usecase.LoginUseCase
import org.koin.dsl.module

val loginDomainModule = module {
    factory { LoginUseCase(get()) }
}