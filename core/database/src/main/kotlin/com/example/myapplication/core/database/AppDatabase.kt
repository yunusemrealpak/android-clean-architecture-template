package com.example.myapplication.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myapplication.core.database.converter.DateConverter
import com.example.myapplication.core.database.dao.UserDao
import com.example.myapplication.core.database.entity.UserEntity

/**
 * Main Room database for the application.
 *
 * Add DAOs and entities here as the application grows.
 */
@Database(
    entities = [
        UserEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    companion object {
        const val DATABASE_NAME = "myapplication_database"
    }
}
