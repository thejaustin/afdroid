package dev.afdroid.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.afdroid.data.repository.AppRepositoryImpl
import dev.afdroid.data.repository.RepoRepositoryImpl
import dev.afdroid.domain.repository.AppRepository
import dev.afdroid.domain.repository.RepoRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindAppRepository(impl: AppRepositoryImpl): AppRepository

    @Binds @Singleton
    abstract fun bindRepoRepository(impl: RepoRepositoryImpl): RepoRepository
}
