package com.codeturtle.shoppingapp.common.di

import androidx.compose.runtime.Composable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.codeturtle.shoppingapp.common.utils.TokenCipher
import okio.Path.Companion.toPath
import platform.Foundation.NSHomeDirectory
import org.koin.core.module.Module
import org.koin.dsl.module

@Composable
actual fun platformTokenStorageModule(): Module = module {
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath(
            produceFile = {
                "${NSHomeDirectory()}/Library/secure_token_storage.preferences_pb".toPath()
            }
        )
    }
    single<TokenCipher> { IosTokenCipher() }
}
