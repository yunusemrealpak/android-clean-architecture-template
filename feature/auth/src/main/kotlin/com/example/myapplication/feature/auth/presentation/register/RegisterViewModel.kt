package com.example.myapplication.feature.auth.presentation.register

import com.example.myapplication.core.common.base.BaseViewModel
import com.example.myapplication.core.common.base.UiEvent
import com.example.myapplication.core.common.base.UiState
import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.feature.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
) : BaseViewModel<RegisterUiState, RegisterEvent>() {

    override fun initialState(): RegisterUiState = RegisterUiState()

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.NameChanged -> {
                updateState {
                    copy(
                        name = action.name,
                        nameError = null,
                        errorMessage = null,
                    )
                }
            }
            is RegisterAction.EmailChanged -> {
                updateState {
                    copy(
                        email = action.email,
                        emailError = null,
                        errorMessage = null,
                    )
                }
            }
            is RegisterAction.PasswordChanged -> {
                updateState {
                    copy(
                        password = action.password,
                        passwordError = null,
                        errorMessage = null,
                    )
                }
            }
            is RegisterAction.ConfirmPasswordChanged -> {
                updateState {
                    copy(
                        confirmPassword = action.confirmPassword,
                        confirmPasswordError = null,
                        errorMessage = null,
                    )
                }
            }
            is RegisterAction.TogglePasswordVisibility -> {
                updateState { copy(isPasswordVisible = !isPasswordVisible) }
            }
            is RegisterAction.Register -> register()
            is RegisterAction.NavigateToLogin -> {
                sendEvent(RegisterEvent.NavigateToLogin)
            }
        }
    }

    private fun register() {
        val state = currentState

        launchWithResult(
            onLoading = { updateState { copy(isLoading = true, errorMessage = null) } },
            onSuccess = {
                sendEvent(RegisterEvent.RegisterSuccess)
            },
            onError = { exception ->
                handleRegisterError(exception)
            },
            onComplete = { updateState { copy(isLoading = false) } },
        ) {
            registerUseCase(state.name, state.email, state.password, state.confirmPassword)
        }
    }

    private fun handleRegisterError(exception: AppException) {
        when (exception) {
            is AppException.Validation.EmptyField -> {
                when (exception.field) {
                    "Name" -> updateState { copy(nameError = exception.message) }
                    "Email" -> updateState { copy(emailError = exception.message) }
                    "Password" -> updateState { copy(passwordError = exception.message) }
                    "ConfirmPassword" -> updateState { copy(confirmPasswordError = exception.message) }
                    else -> updateState { copy(errorMessage = exception.message) }
                }
            }
            is AppException.Validation.InvalidInput -> {
                when (exception.field) {
                    "email" -> updateState { copy(emailError = exception.message) }
                    "password" -> updateState { copy(passwordError = exception.message) }
                    "confirmPassword" -> updateState { copy(confirmPasswordError = exception.message) }
                    else -> updateState { copy(errorMessage = exception.message) }
                }
            }
            is AppException.Business.DuplicateEntry -> {
                updateState { copy(emailError = "This email is already registered") }
            }
            else -> {
                updateState { copy(errorMessage = exception.message) }
            }
        }
    }
}

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val errorMessage: String? = null,
) : UiState {
    val isFormValid: Boolean
        get() = name.isNotBlank() && email.isNotBlank() &&
                password.isNotBlank() && confirmPassword.isNotBlank()
}

sealed interface RegisterEvent : UiEvent {
    data object RegisterSuccess : RegisterEvent
    data object NavigateToLogin : RegisterEvent
}

sealed interface RegisterAction {
    data class NameChanged(val name: String) : RegisterAction
    data class EmailChanged(val email: String) : RegisterAction
    data class PasswordChanged(val password: String) : RegisterAction
    data class ConfirmPasswordChanged(val confirmPassword: String) : RegisterAction
    data object TogglePasswordVisibility : RegisterAction
    data object Register : RegisterAction
    data object NavigateToLogin : RegisterAction
}
