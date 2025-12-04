package com.example.myapplication.di

import com.example.myapplication.core.network.interceptor.AuthTokenProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAuthTokenProvider(): AuthTokenProvider {
        return object : AuthTokenProvider {
            // In a real app, implement with DataStore or secure storage
            private var accessToken: String? = null
            private var refreshToken: String? = null

            override fun getAccessToken(): String? = accessToken

            override fun getRefreshToken(): String? = refreshToken

            override suspend fun refreshToken(): String? {
                // Implement token refresh logic
                return null
            }

            override fun clearTokens() {
                accessToken = null
                refreshToken = null
            }
        }
    }
}
