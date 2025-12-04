package com.example.myapplication.feature.auth.domain.usecase

import com.example.myapplication.core.common.dispatcher.AppDispatchers
import com.example.myapplication.core.common.dispatcher.Dispatcher
import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.auth.domain.model.AuthSession
import com.example.myapplication.feature.auth.domain.model.Credentials
import com.example.myapplication.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Use case for user login
 */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    @Dispatcher(AppDispatchers.IO) private val dispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthSession> {
        return withContext(dispatcher) {
            // Validation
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

            // Execute login
            authRepository.login(Credentials(email, password))
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
