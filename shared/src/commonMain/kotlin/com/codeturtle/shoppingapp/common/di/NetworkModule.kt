package com.codeturtle.shoppingapp.common.di

import com.codeturtle.shoppingapp.common.utils.HttpClientProvider
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType.Application.Json
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module


val networkModule = module {

    single<HttpClient> {
        HttpClientProvider.client
    }

}