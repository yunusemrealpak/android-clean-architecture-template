package com.example.myapplication.feature.home.data.repository

import com.example.myapplication.core.common.dispatcher.AppDispatchers
import com.example.myapplication.core.common.dispatcher.Dispatcher
import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.home.data.datasource.UserLocalDataSource
import com.example.myapplication.feature.home.data.mapper.toDomain
import com.example.myapplication.feature.home.data.mapper.toDomainList
import com.example.myapplication.feature.home.data.mapper.toEntity
import com.example.myapplication.feature.home.domain.model.User
import com.example.myapplication.feature.home.domain.repository.UserRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of UserRepository.
 *
 * This repository implements offline-first strategy:
 * 1. Returns cached data from local database immediately
 * 2. Fetches fresh data from network in background
 * 3. Updates local cache with new data
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val localDataSource: UserLocalDataSource,
    @Dispatcher(AppDispatchers.IO) private val dispatcher: CoroutineDispatcher,
) : UserRepository {

    override fun getUsers(): Flow<Result<List<User>>> {
        return localDataSource.getAllUsers()
            .map { entities ->
                Result.Success(entities.toDomainList()) as Result<List<User>>
            }
            .catch { e ->
                Timber.e(e, "Error getting users from local database")
                emit(Result.Error(AppException.Local.DatabaseError(cause = e)))
            }
            .flowOn(dispatcher)
    }

    override fun getUserById(userId: String): Flow<Result<User>> {
        return localDataSource.getUserById(userId)
            .map { entity ->
                if (entity != null) {
                    Result.Success(entity.toDomain()) as Result<User>
                } else {
                    Result.Error(AppException.Business.UserNotFound())
                }
            }
            .catch { e ->
                Timber.e(e, "Error getting user by id from local database")
                emit(Result.Error(AppException.Local.DatabaseError(cause = e)))
            }
            .flowOn(dispatcher)
    }

    override suspend fun refreshUsers(): Result<Unit> = withContext(dispatcher) {
        try {
            // In a real app, fetch from network and update local database
            // val remoteUsers = remoteDataSource.getUsers()
            // localDataSource.upsertUsers(remoteUsers.toEntityList())
            Result.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Error refreshing users")
            Result.Error(AppException.Unknown(e.message ?: "Unknown error", e))
        }
    }

    override fun searchUsers(query: String): Flow<Result<List<User>>> {
        return localDataSource.getAllUsers()
            .map { entities ->
                val filtered = entities.filter { entity ->
                    entity.name.contains(query, ignoreCase = true) ||
                            entity.email.contains(query, ignoreCase = true)
                }
                Result.Success(filtered.toDomainList()) as Result<List<User>>
            }
            .catch { e ->
                Timber.e(e, "Error searching users")
                emit(Result.Error(AppException.Local.DatabaseError(cause = e)))
            }
            .flowOn(dispatcher)
    }
}
