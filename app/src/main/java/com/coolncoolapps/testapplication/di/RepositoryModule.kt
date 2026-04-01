package com.coolncoolapps.testapplication.di

import com.coolncoolapps.testapplication.data.repository.AuthRepositoryImpl
import com.coolncoolapps.testapplication.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Uses [@Binds] (not [@Provides]) because we only need to tell Hilt which
 * concrete class implements the interface — no construction logic is needed.
 * This generates slightly less code than a @Provides function.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl,
    ): AuthRepository
}

