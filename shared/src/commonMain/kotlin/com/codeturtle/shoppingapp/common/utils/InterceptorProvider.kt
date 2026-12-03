package com.codeturtle.shoppingapp.common.utils

import io.ktor.client.plugins.auth.providers.BearerTokens

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.http.encodedPath


object AuthInterceptor {

    fun install(config: HttpClientConfig<*>) {
        config.install(Auth) {
            bearer {
                // Attach "Authorization: Bearer <token>" to outgoing requests
               /* loadTokens {
                    val token = TokenStorage.getToken()
                    if (!token.isNullOrBlank()) {
                        BearerTokens(accessToken = token, refreshToken = null)
                    } else {
                        null
                    }
                }*/

                // Skip attaching token on public login endpoint
                sendWithoutRequest { request ->
                    val path = request.url.encodedPath
                    !path.endsWith("auth/login")
                }
            }
        }
    }

    fun clearToken(client: HttpClient) {
        client.authProvider<BearerAuthProvider>()?.clearToken()
    }
}