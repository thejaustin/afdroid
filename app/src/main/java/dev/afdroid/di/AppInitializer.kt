package dev.afdroid.di

import android.content.Context
import androidx.startup.Initializer
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import dev.afdroid.data.local.db.dao.RepoDao
import dev.afdroid.data.local.db.entity.toEntity
import dev.afdroid.domain.model.DefaultRepos
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppInitializer : Initializer<Unit> {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface AppInitializerEntryPoint {
        fun repoDao(): RepoDao
    }

    override fun create(context: Context) {
        val entryPoint = EntryPointAccessors.fromApplication(
            context.applicationContext,
            AppInitializerEntryPoint::class.java
        )
        CoroutineScope(Dispatchers.IO).launch {
            val dao = entryPoint.repoDao()
            val existing = dao.observeAll().first()
            if (existing.isEmpty()) {
                DefaultRepos.forEach { repo ->
                    dao.insert(repo.toEntity())
                }
            }
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
