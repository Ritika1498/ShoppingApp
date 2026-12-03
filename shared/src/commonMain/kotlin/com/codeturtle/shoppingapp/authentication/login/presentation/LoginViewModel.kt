package com.codeturtle.shoppingapp.authentication.login.presentation

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeturtle.shoppingapp.authentication.login.data.model.LoginRequest
import com.codeturtle.shoppingapp.authentication.login.domain.usecase.LoginUseCase
import com.codeturtle.shoppingapp.common.utils.Resource
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class LoginViewModel(
    private val useCase: LoginUseCase
) : ViewModel() {


    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    private val _loginResponse = mutableStateOf(LoginState())
   val loginResponse: State<LoginState> = _loginResponse

    private val _responseEvent = MutableSharedFlow<ResponseEvent>()
    val responseEvent: SharedFlow<ResponseEvent> = _responseEvent

    fun onEvent(uiEvent: LoginEvent) {
        when (uiEvent) {

            is LoginEvent.UsernameChanged ->  _uiState.value = _uiState.value.copy(
                username = uiEvent.value
            )

            is LoginEvent.PasswordChanged -> {
                _uiState.value = _uiState.value.copy(
                    password = uiEvent.value
                )
            }
            LoginEvent.SubmitLogin -> loginForm()

        }
    }

    private fun loginForm() {
        val loginRequest = LoginRequest(
            username = uiState.value.username,
            password = uiState.value.password
        )
        loginUser(loginRequest)
        viewModelScope.launch {
            _responseEvent.emit(ResponseEvent.Login)
        }
    }

    private fun loginUser(request: LoginRequest) = viewModelScope.launch {
        useCase(request).onEach {
            when (it) {
                Resource.Loading -> {
                    _loginResponse.value = LoginState(isLoading = true)
                }

                is Resource.Error -> {
                    _loginResponse.value = LoginState(errorMessage = it.errorMessage.orEmpty())
                }


                is Resource.Success -> {
                    _loginResponse.value = LoginState(data = it.data)
                }
            }
        }.launchIn(viewModelScope)
    }

}