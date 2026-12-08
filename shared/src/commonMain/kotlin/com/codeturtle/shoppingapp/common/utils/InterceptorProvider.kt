package com.codeturtle.shoppingapp.common.utils

import com.codeturtle.shoppingapp.common.constants.BASE_URL
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.encodedPath

private val apiBaseUrl = Url(BASE_URL)

private class TokenAuthPluginConfig {
    lateinit var tokenStorage: TokenStorage
}

private val TokenAuthPlugin = createClientPlugin(
    name = "TokenAuthPlugin",
    createConfiguration = ::TokenAuthPluginConfig
) {
    val tokenStorage = pluginConfig.tokenStorage

    onRequest { request, _ ->
        val isLoginRequest = request.url.encodedPath.endsWith("auth/login")
        val isApiRequest = request.url.host == apiBaseUrl.host &&
            request.url.protocol.name == apiBaseUrl.protocol.name
        if (isApiRequest && !isLoginRequest &&
            request.headers[HttpHeaders.Authorization] == null
        ) {
            tokenStorage.getToken()
                ?.takeIf(String::isNotBlank)
                ?.let { token ->
                    request.headers.append(HttpHeaders.Authorization, "Bearer $token")
                }
        }
    }
}

object AuthInterceptor {
    fun install(config: HttpClientConfig<*>, tokenStorage: TokenStorage) {
        config.install(TokenAuthPlugin) {
            this.tokenStorage = tokenStorage
        }
    }

    suspend fun clearToken(tokenStorage: TokenStorage) {
        tokenStorage.clearToken()
    }
}
