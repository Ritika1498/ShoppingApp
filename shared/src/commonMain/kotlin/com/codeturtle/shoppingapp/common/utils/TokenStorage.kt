package com.codeturtle.shoppingapp.common.utils

interface TokenStorage {
    suspend fun getToken(): String?
    suspend fun saveToken(token: String)
    suspend fun clearToken()
}

class InMemoryTokenStorage : TokenStorage {
    private var currentToken: String? = null

    override suspend fun getToken(): String? = currentToken

    override suspend fun saveToken(token: String) {
        currentToken = token
    }

    override suspend fun clearToken() {
        currentToken = null
    }
}