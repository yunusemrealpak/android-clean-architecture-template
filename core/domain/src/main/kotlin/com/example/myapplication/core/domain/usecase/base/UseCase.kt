package com.example.myapplication.core.domain.usecase.base

import com.example.myapplication.core.common.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Base class for suspend use cases (one-shot operations).
 *
 * @param P The input parameter type
 * @param R The result type
 */
abstract class UseCase<in P, R>(
    private val dispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(parameters: P): Result<R> {
        return withContext(dispatcher) {
            try {
                execute(parameters)
            } catch (e: Exception) {
                Result.Error(
                    com.example.myapplication.core.common.result.AppException.Unknown(
                        e.message ?: "Unknown error",
                        e
                    )
                )
            }
        }
    }

    protected abstract suspend fun execute(parameters: P): Result<R>
}

/**
 * Base class for use cases without parameters.
 */
abstract class NoParamUseCase<R>(
    private val dispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(): Result<R> {
        return withContext(dispatcher) {
            try {
                execute()
            } catch (e: Exception) {
                Result.Error(
                    com.example.myapplication.core.common.result.AppException.Unknown(
                        e.message ?: "Unknown error",
                        e
                    )
                )
            }
        }
    }

    protected abstract suspend fun execute(): Result<R>
}

/**
 * Base class for Flow-based use cases (reactive streams).
 *
 * @param P The input parameter type
 * @param R The result type
 */
abstract class FlowUseCase<in P, R>(
    private val dispatcher: CoroutineDispatcher,
) {
    operator fun invoke(parameters: P): Flow<Result<R>> {
        return execute(parameters)
            .catch { e ->
                emit(
                    Result.Error(
                        com.example.myapplication.core.common.result.AppException.Unknown(
                            e.message ?: "Unknown error",
                            e as? Exception
                        )
                    )
                )
            }
            .flowOn(dispatcher)
    }

    protected abstract fun execute(parameters: P): Flow<Result<R>>
}

/**
 * Base class for Flow-based use cases without parameters.
 */
abstract class NoParamFlowUseCase<R>(
    private val dispatcher: CoroutineDispatcher,
) {
    operator fun invoke(): Flow<Result<R>> {
        return execute()
            .catch { e ->
                emit(
                    Result.Error(
                        com.example.myapplication.core.common.result.AppException.Unknown(
                            e.message ?: "Unknown error",
                            e as? Exception
                        )
                    )
                )
            }
            .flowOn(dispatcher)
    }

    protected abstract fun execute(): Flow<Result<R>>
}
