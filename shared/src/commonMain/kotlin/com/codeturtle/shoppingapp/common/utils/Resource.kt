package com.codeturtle.shoppingapp.common.utils

sealed class Resource<out T>(
    val data: T? = null,
    val errorMessage: String? = null
) {
    data object Loading : Resource<Nothing>()
    class Success<T>(data: T?) : Resource<T>(data = data)
    class Error(error: String?) : Resource<Nothing>(errorMessage = error)
}