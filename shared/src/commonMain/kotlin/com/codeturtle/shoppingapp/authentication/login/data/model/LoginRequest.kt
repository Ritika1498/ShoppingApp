package com.codeturtle.shoppingapp.authentication.login.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val username: String, val password: String)
