package com.example.myapplication.feature.home.domain.repository

import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.home.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for User data.
 *
 * Defines the contract for accessing user data. Implementation details
 * (network, database, caching strategy) are hidden from the domain layer.
 */
interface UserRepository {

    /**
     * Get all users as a Flow (reactive stream).
     */
    fun getUsers(): Flow<Result<List<User>>>

    /**
     * Get a specific user by ID as a Flow.
     */
    fun getUserById(userId: String): Flow<Result<User>>

    /**
     * Refresh users from remote source.
     */
    suspend fun refreshUsers(): Result<Unit>

    /**
     * Search users by query.
     */
    fun searchUsers(query: String): Flow<Result<List<User>>>
}
