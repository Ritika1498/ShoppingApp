package com.codeturtle.shoppingapp.authentication.login.presentation

import com.codeturtle.shoppingapp.authentication.login.domain.model.LoginResponse

data class LoginState(
    val isLoading: Boolean = false,
    val data: LoginResponse? = null,
    val errorMessage: String = ""
)