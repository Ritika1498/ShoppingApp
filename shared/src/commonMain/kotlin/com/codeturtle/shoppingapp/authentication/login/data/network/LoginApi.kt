package com.codeturtle.shoppingapp.authentication.login.data.network

import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.authentication.login.domain.model.LoginResponse

interface LoginApi {

    suspend fun login(request: LoginRequest): LoginResponse
}