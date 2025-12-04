package com.example.myapplication.feature.home.domain.usecase

import com.example.myapplication.core.common.dispatcher.AppDispatchers
import com.example.myapplication.core.common.dispatcher.Dispatcher
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.core.domain.usecase.base.NoParamFlowUseCase
import com.example.myapplication.feature.home.domain.model.User
import com.example.myapplication.feature.home.domain.repository.UserRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for getting all users.
 */
class GetUsersUseCase @Inject constructor(
    private val userRepository: UserRepository,
    @Dispatcher(AppDispatchers.IO) dispatcher: CoroutineDispatcher,
) : NoParamFlowUseCase<List<User>>(dispatcher) {

    override fun execute(): Flow<Result<List<User>>> {
        return userRepository.getUsers()
    }
}
