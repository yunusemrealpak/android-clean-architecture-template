package com.example.myapplication.feature.auth.presentation.login

import com.example.myapplication.core.common.base.BaseViewModel
import com.example.myapplication.core.common.base.UiEvent
import com.example.myapplication.core.common.base.UiState
import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : BaseViewModel<LoginUiState, LoginEvent>() {

    override fun initialState(): LoginUiState = LoginUiState()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged -> {
                updateState {
                    copy(
                        email = action.email,
                        emailError = null,
                        errorMessage = null,
                    )
                }
            }
            is LoginAction.PasswordChanged -> {
                updateState {
                    copy(
                        password = action.password,
                        passwordError = null,
                        errorMessage = null,
                    )
                }
            }
            is LoginAction.TogglePasswordVisibility -> {
                updateState { copy(isPasswordVisible = !isPasswordVisible) }
            }
            is LoginAction.Login -> login()
            is LoginAction.NavigateToRegister -> {
                sendEvent(LoginEvent.NavigateToRegister)
            }
        }
    }

    private fun login() {
        val state = currentState

        launchWithResult(
            onLoading = { updateState { copy(isLoading = true, errorMessage = null) } },
            onSuccess = {
                sendEvent(LoginEvent.LoginSuccess)
            },
            onError = { exception ->
                handleLoginError(exception)
            },
            onComplete = { updateState { copy(isLoading = false) } },
        ) {
            loginUseCase(state.email, state.password)
        }
    }

    private fun handleLoginError(exception: AppException) {
        when (exception) {
            is AppException.Validation.EmptyField -> {
                when (exception.field) {
                    "Email" -> updateState { copy(emailError = exception.message) }
                    "Password" -> updateState { copy(passwordError = exception.message) }
                    else -> updateState { copy(errorMessage = exception.message) }
                }
            }
            is AppException.Validation.InvalidInput -> {
                when (exception.field) {
                    "email" -> updateState { copy(emailError = exception.message) }
                    "password" -> updateState { copy(passwordError = exception.message) }
                    else -> updateState { copy(errorMessage = exception.message) }
                }
            }
            is AppException.Network.Unauthorized -> {
                updateState { copy(errorMessage = "Invalid email or password") }
            }
            else -> {
                updateState { copy(errorMessage = exception.message) }
            }
        }
    }
}

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
) : UiState {
    val isFormValid: Boolean
        get() = email.isNotBlank() && password.isNotBlank()
}

sealed interface LoginEvent : UiEvent {
    data object LoginSuccess : LoginEvent
    data object NavigateToRegister : LoginEvent
}

sealed interface LoginAction {
    data class EmailChanged(val email: String) : LoginAction
    data class PasswordChanged(val password: String) : LoginAction
    data object TogglePasswordVisibility : LoginAction
    data object Login : LoginAction
    data object NavigateToRegister : LoginAction
}
