package dev.afdroid.domain.repository

import androidx.paging.PagingData
import dev.afdroid.domain.model.App
import dev.afdroid.domain.model.AppVersion
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun pagingApps(repoId: Long? = null, category: String? = null): Flow<PagingData<App>>
    fun pagingSearch(query: String): Flow<PagingData<App>>
    fun observeCategories(): Flow<List<String>>
    suspend fun getApp(packageName: String, repoId: Long): App?
    suspend fun getVersions(packageName: String, repoId: Long): List<AppVersion>
    suspend fun getSuggestedVersion(packageName: String, repoId: Long): AppVersion?
    suspend fun getRecentlyUpdated(since: Long = 0L, limit: Int = 20): List<App>
}
