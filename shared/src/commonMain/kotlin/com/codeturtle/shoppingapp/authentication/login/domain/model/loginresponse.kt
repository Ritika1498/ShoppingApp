package com.codeturtle.shoppingapp.authentication.login.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val token: String
)