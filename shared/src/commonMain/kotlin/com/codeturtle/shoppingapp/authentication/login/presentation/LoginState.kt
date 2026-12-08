package com.codeturtle.shoppingapp.authentication.login.presentation

data class LoginState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String = ""
)