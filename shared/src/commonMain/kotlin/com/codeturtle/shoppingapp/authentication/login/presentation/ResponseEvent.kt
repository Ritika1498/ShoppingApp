package com.codeturtle.shoppingapp.authentication.login.presentation

sealed interface ResponseEvent {
    object Login: ResponseEvent
}