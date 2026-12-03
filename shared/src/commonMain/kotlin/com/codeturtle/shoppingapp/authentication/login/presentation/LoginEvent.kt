package com.codeturtle.shoppingapp.authentication.login.presentation

sealed class LoginEvent {
    data class UsernameChanged(val value: String) : LoginEvent()
    data class PasswordChanged(val value: String) : LoginEvent()
    data object SubmitLogin : LoginEvent()
}