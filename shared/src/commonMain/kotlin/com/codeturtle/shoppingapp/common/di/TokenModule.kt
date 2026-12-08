package com.codeturtle.shoppingapp.common.di

import androidx.compose.runtime.Composable
import com.codeturtle.shoppingapp.common.utils.DataStoreTokenStorage
import com.codeturtle.shoppingapp.common.utils.TokenStorage
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
expect fun platformTokenStorageModule(): Module

val tokenStorageModule = module {
    single<TokenStorage> { DataStoreTokenStorage(get(), get()) }
}