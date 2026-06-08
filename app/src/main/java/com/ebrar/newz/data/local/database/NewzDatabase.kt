package com.ebrar.newz.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ebrar.newz.data.local.dao.FavoriteArticleDao
import com.ebrar.newz.data.local.entity.FavoriteArticleEntity

@Database(entities = [FavoriteArticleEntity::class], version = 1, exportSchema = false)
abstract class NewzDatabase : RoomDatabase() {
    abstract fun favoriteArticleDao(): FavoriteArticleDao
}
