package com.codeturtle.shoppingapp.common.di

import com.codeturtle.shoppingapp.common.utils.HttpClientProvider
import com.codeturtle.shoppingapp.common.utils.InMemoryTokenStorage
import com.codeturtle.shoppingapp.common.utils.TokenStorage
import io.ktor.client.HttpClient
import org.koin.dsl.module

val tokenModule = module {

    single<TokenStorage> {
        InMemoryTokenStorage()
    }

}