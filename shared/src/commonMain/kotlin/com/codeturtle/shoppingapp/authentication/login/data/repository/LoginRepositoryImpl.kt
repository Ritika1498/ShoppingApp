package com.codeturtle.shoppingapp.authentication.login.data.repository

import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.authentication.login.data.network.LoginApi
import com.codeturtle.shoppingapp.authentication.login.domain.model.LoginResponse
import com.codeturtle.shoppingapp.authentication.login.domain.repository.LoginRepository
import com.codeturtle.shoppingapp.common.utils.Resource

class LoginRepositoryImpl(private val loginApi: LoginApi) : LoginRepository {
    override suspend fun login(loginRequest: LoginRequest): LoginResponse =
        loginApi.login(loginRequest)
}