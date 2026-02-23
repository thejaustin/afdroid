package dev.afdroid.data.repository

import android.content.pm.PackageManager
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import dev.afdroid.data.local.db.dao.AppDao
import dev.afdroid.data.local.db.entity.toDomain
import dev.afdroid.domain.model.App
import dev.afdroid.domain.model.AppVersion
import dev.afdroid.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepositoryImpl @Inject constructor(
    private val appDao: AppDao,
    @ApplicationContext private val context: Context
) : AppRepository {

    private val pm: PackageManager = context.packageManager

    override fun pagingApps(repoId: Long?, category: String?): Flow<PagingData<App>> =
        Pager(PagingConfig(pageSize = 30, enablePlaceholders = false)) {
            appDao.pagingByCategory(category, repoId)
        }.flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain(getInstalledVersion(entity.packageName)) }
        }

    override fun pagingSearch(query: String): Flow<PagingData<App>> =
        Pager(PagingConfig(pageSize = 30, enablePlaceholders = false)) {
            appDao.pagingSearch(query)
        }.flow.map { pagingData ->
            pagingData.map { entity -> entity.toDomain(getInstalledVersion(entity.packageName)) }
        }

    override fun observeCategories(): Flow<List<String>> =
        appDao.observeCategories().map { raw ->
            raw.flatMap { it.split("\u001F") }.distinct().sorted()
        }

    override suspend fun getApp(packageName: String, repoId: Long): App? =
        appDao.getApp(packageName, repoId)?.toDomain(getInstalledVersion(packageName))

    override suspend fun getVersions(packageName: String, repoId: Long): List<AppVersion> =
        appDao.getVersions(packageName, repoId).map { it.toDomain() }

    override suspend fun getSuggestedVersion(packageName: String, repoId: Long): AppVersion? {
        val app = appDao.getApp(packageName, repoId) ?: return null
        return appDao.getVersion(packageName, repoId, app.suggestedVersionCode)?.toDomain()
            ?: appDao.getVersions(packageName, repoId).firstOrNull()?.toDomain()
    }

    override suspend fun getRecentlyUpdated(since: Long, limit: Int): List<App> =
        appDao.getRecentlyUpdated(since, limit).map { entity ->
            entity.toDomain(getInstalledVersion(entity.packageName))
        }

    private fun getInstalledVersion(packageName: String): Long =
        runCatching {
            pm.getPackageInfo(packageName, 0).longVersionCode
        }.getOrDefault(0L)
}
