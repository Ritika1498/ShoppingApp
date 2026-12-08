package com.codeturtle.shoppingapp.common.di

import com.codeturtle.shoppingapp.common.utils.HttpClientProvider
import io.ktor.client.HttpClient
import org.koin.dsl.module


val networkModule = module {

    single<HttpClient> {
        HttpClientProvider.create(get())
    }

}