package com.ebrar.newz.di

import android.content.Context
import androidx.room.Room
import com.ebrar.newz.data.local.dao.FavoriteArticleDao
import com.ebrar.newz.data.local.database.NewzDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NewzDatabase {
        return Room.databaseBuilder(
            context,
            NewzDatabase::class.java,
            "newz_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideFavoriteArticleDao(database: NewzDatabase): FavoriteArticleDao {
        return database.favoriteArticleDao()
    }
}
