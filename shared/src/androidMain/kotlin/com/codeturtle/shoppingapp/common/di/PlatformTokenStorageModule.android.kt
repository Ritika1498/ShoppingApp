package com.codeturtle.shoppingapp.common.di

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.codeturtle.shoppingapp.common.utils.TokenCipher
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
actual fun platformTokenStorageModule(): Module {
    val applicationContext = LocalContext.current.applicationContext
    return module {
        single<DataStore<Preferences>> { applicationContext.tokenDataStore }
        single<TokenCipher> { AndroidTokenCipher() }
    }
}

private val Context.tokenDataStore: DataStore<Preferences> by preferencesDataStore(
    name = TOKEN_DATASTORE_NAME
)

private const val TOKEN_DATASTORE_NAME = "secure_token_storage"
