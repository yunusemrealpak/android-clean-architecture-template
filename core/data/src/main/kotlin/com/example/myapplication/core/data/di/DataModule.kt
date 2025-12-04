package com.example.myapplication.core.data.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Data module for shared repository bindings.
 * Feature-specific repositories are bound in their respective feature modules.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    // Add shared repository bindings here if needed in the future
}
