package dev.afdroid.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.afdroid.data.local.db.AfdroidDatabase
import dev.afdroid.data.local.db.dao.AppDao
import dev.afdroid.data.local.db.dao.RepoDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AfdroidDatabase =
        Room.databaseBuilder(context, AfdroidDatabase::class.java, AfdroidDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideRepoDao(db: AfdroidDatabase): RepoDao = db.repoDao()
    @Provides fun provideAppDao(db: AfdroidDatabase): AppDao = db.appDao()
}
