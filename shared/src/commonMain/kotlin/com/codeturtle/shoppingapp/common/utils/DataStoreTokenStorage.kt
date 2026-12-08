package com.codeturtle.shoppingapp.common.utils

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first

class DataStoreTokenStorage(
    private val dataStore: DataStore<Preferences>,
    private val tokenCipher: TokenCipher
) : TokenStorage {
    private val tokenKey = stringPreferencesKey(TOKEN_KEY)

    override suspend fun getToken(): String? {
        val encryptedToken = dataStore.data.first()[tokenKey] ?: return null
        return tokenCipher.decrypt(encryptedToken)
    }

    override suspend fun saveToken(token: String) {
        require(token.isNotBlank()) { "Token must not be blank" }
        val encryptedToken = tokenCipher.encrypt(token)
        dataStore.edit { preferences ->
            preferences[tokenKey] = encryptedToken
        }
    }

    override suspend fun clearToken() {
        dataStore.edit { preferences ->
            preferences.remove(tokenKey)
        }
    }

    private companion object {
        const val TOKEN_KEY = "access_token"
    }
}
