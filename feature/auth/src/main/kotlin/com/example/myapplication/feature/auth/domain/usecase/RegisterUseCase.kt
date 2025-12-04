package com.example.myapplication.feature.auth.domain.usecase

import com.example.myapplication.core.common.dispatcher.AppDispatchers
import com.example.myapplication.core.common.dispatcher.Dispatcher
import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.auth.domain.model.AuthSession
import com.example.myapplication.feature.auth.domain.model.RegistrationData
import com.example.myapplication.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Use case for user registration
 */
class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    @Dispatcher(AppDispatchers.IO) private val dispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): Result<AuthSession> {
        return withContext(dispatcher) {
            // Validation
            if (name.isBlank()) {
                return@withContext Result.Error(
                    AppException.Validation.EmptyField("Name")
                )
            }

            if (email.isBlank()) {
                return@withContext Result.Error(
                    AppException.Validation.EmptyField("Email")
                )
            }

            if (!isValidEmail(email)) {
                return@withContext Result.Error(
                    AppException.Validation.InvalidInput("Invalid email format", "email")
                )
            }

            if (password.isBlank()) {
                return@withContext Result.Error(
                    AppException.Validation.EmptyField("Password")
                )
            }

            if (password.length < 6) {
                return@withContext Result.Error(
                    AppException.Validation.InvalidInput(
                        "Password must be at least 6 characters",
                        "password"
                    )
                )
            }

            if (password != confirmPassword) {
                return@withContext Result.Error(
                    AppException.Validation.InvalidInput(
                        "Passwords do not match",
                        "confirmPassword"
                    )
                )
            }

            // Execute registration
            authRepository.register(RegistrationData(name, email, password))
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
