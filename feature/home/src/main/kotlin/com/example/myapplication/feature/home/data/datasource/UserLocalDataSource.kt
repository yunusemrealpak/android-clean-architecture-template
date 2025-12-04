package com.example.myapplication.feature.home.data.datasource

import com.example.myapplication.core.database.dao.UserDao
import com.example.myapplication.core.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local data source for User data using Room database.
 */
@Singleton
class UserLocalDataSource @Inject constructor(
    private val userDao: UserDao,
) {

    fun getAllUsers(): Flow<List<UserEntity>> {
        return userDao.getAllUsers()
    }

    fun getUserById(userId: String): Flow<UserEntity?> {
        return userDao.getUserById(userId)
    }

    suspend fun getUserByIdOneShot(userId: String): UserEntity? {
        return userDao.getUserByIdOneShot(userId)
    }

    suspend fun insertUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun insertUsers(users: List<UserEntity>) {
        userDao.insertUsers(users)
    }

    suspend fun upsertUser(user: UserEntity) {
        userDao.upsertUser(user)
    }

    suspend fun upsertUsers(users: List<UserEntity>) {
        userDao.upsertUsers(users)
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(user: UserEntity) {
        userDao.deleteUser(user)
    }

    suspend fun deleteUserById(userId: String) {
        userDao.deleteUserById(userId)
    }

    suspend fun deleteAllUsers() {
        userDao.deleteAllUsers()
    }
}
