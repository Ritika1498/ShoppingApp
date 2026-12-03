package com.codeturtle.shoppingapp.authentication.login.data.network

import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.authentication.login.domain.model.LoginResponse
import com.codeturtle.shoppingapp.common.constants.LOGIN
import com.codeturtle.shoppingapp.common.utils.HttpClientProvider.client
import com.codeturtle.shoppingapp.common.utils.Resource
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse

interface LoginApi {

    suspend fun login(request: LoginRequest): LoginResponse
}