package com.ebrar.newz.di

import com.ebrar.newz.data.repository.FavoriteRepository
import com.ebrar.newz.data.repository.FavoriteRepositoryImpl
import com.ebrar.newz.data.repository.NewsRepository
import com.ebrar.newz.data.repository.NewsRepositoryImpl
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
    abstract fun bindNewsRepository(impl: NewsRepositoryImpl): NewsRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(impl: FavoriteRepositoryImpl): FavoriteRepository
}
