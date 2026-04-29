package com.jed.twse.di

import com.jed.twse.data.repository.TwseRepository
import com.jed.twse.data.repository.TwseRepositoryImpl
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
    abstract fun bindTwseRepository(
        twseRepositoryImpl: TwseRepositoryImpl
    ): TwseRepository
}