package com.codeturtle.shoppingapp.authentication.login.data.di

import com.codeturtle.shoppingapp.authentication.login.data.network.LoginApi
import com.codeturtle.shoppingapp.authentication.login.data.network.LoginApiImpl
import com.codeturtle.shoppingapp.authentication.login.data.repository.LoginRepositoryImpl
import com.codeturtle.shoppingapp.authentication.login.domain.repository.LoginRepository
import io.ktor.client.HttpClient
import org.koin.dsl.module

val loginDataModule = module {
    single<LoginApi> { LoginApiImpl(get<HttpClient>()) }
    single<LoginRepository> { LoginRepositoryImpl(get()) }
}