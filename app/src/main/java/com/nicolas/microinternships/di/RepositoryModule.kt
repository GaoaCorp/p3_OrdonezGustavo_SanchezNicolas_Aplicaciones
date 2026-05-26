package com.nicolas.microinternships.di

import com.nicolas.microinternships.core.data.repository.AuthRepositoryImpl
import com.nicolas.microinternships.core.data.repository.TareaRepositoryImpl
import com.nicolas.microinternships.core.domain.repository.AuthRepository
import com.nicolas.microinternships.core.domain.repository.TareaRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTareaRepository(impl: TareaRepositoryImpl): TareaRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
