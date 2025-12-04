package com.example.myapplication.feature.home.data.mapper

import com.example.myapplication.core.database.entity.UserEntity
import com.example.myapplication.feature.home.domain.model.User

/**
 * Mapper functions for User domain model.
 *
 * Converts between different layers: Domain <-> Data (Entity/DTO)
 */

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        email = email,
        name = name,
        avatarUrl = avatarUrl,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        email = email,
        name = name,
        avatarUrl = avatarUrl,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

fun List<UserEntity>.toDomainList(): List<User> = map { it.toDomain() }

fun List<User>.toEntityList(): List<UserEntity> = map { it.toEntity() }
