package com.codeturtle.shoppingapp.authentication.login.data.network

import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.authentication.login.domain.model.LoginResponse
import com.codeturtle.shoppingapp.common.constants.LOGIN
import io.ktor.client.call.body
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url

class LoginApiImpl(private val client: HttpClient) : LoginApi {
    override suspend fun login(request: LoginRequest): LoginResponse {
        val response = client.post {
            url(LOGIN)
            setBody(request)
        }

        if (response.status.value !in 200..299) {
            error("Login failed (HTTP ${response.status.value})")
        }

        return response.body()
    }
}