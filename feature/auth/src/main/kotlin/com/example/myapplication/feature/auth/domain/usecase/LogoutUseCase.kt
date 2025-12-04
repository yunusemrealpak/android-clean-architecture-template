package com.example.myapplication.feature.auth.domain.usecase

import com.example.myapplication.core.common.dispatcher.AppDispatchers
import com.example.myapplication.core.common.dispatcher.Dispatcher
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Use case for user logout
 */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    @Dispatcher(AppDispatchers.IO) private val dispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(): Result<Unit> {
        return withContext(dispatcher) {
            authRepository.logout()
        }
    }
}
