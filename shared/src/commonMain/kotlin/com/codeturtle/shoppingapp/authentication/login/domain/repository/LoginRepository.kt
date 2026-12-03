package com.codeturtle.shoppingapp.authentication.login.domain.repository

import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.authentication.login.domain.model.LoginResponse
import com.codeturtle.shoppingapp.common.utils.Resource

interface LoginRepository {

    suspend fun login(loginRequest: LoginRequest): LoginResponse
}