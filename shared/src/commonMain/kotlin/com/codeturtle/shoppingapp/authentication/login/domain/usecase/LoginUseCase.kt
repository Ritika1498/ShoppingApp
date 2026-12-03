package com.codeturtle.shoppingapp.authentication.login.domain.usecase

import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.authentication.login.domain.model.LoginResponse
import com.codeturtle.shoppingapp.authentication.login.domain.repository.LoginRepository
import com.codeturtle.shoppingapp.common.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class LoginUseCase(private val repository: LoginRepository) {
    operator fun invoke(request: LoginRequest): Flow<Resource<LoginResponse>> = flow {
        emit(Resource.Loading)

        try {
            emit(Resource.Success(repository.login(request)))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Login failed"))
        }
    }
}
