package dev.afdroid.data.repository

import dev.afdroid.data.local.db.dao.AppDao
import dev.afdroid.data.local.db.dao.RepoDao
import dev.afdroid.data.local.db.entity.AppEntity
import dev.afdroid.data.local.db.entity.AppVersionEntity
import dev.afdroid.data.local.db.entity.toDomain
import dev.afdroid.data.local.db.entity.toEntity
import dev.afdroid.data.remote.FDroidApiClient
import dev.afdroid.data.remote.dto.AppDto
import dev.afdroid.data.remote.dto.PackageDto
import dev.afdroid.domain.model.FDroidRepo
import dev.afdroid.domain.repository.RepoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RepoRepositoryImpl @Inject constructor(
    private val repoDao: RepoDao,
    private val appDao: AppDao,
    private val apiClient: FDroidApiClient
) : RepoRepository {

    override fun observeAll(): Flow<List<FDroidRepo>> =
        repoDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeEnabled(): Flow<List<FDroidRepo>> =
        repoDao.observeEnabled().map { list -> list.map { it.toDomain() } }

    override suspend fun add(repo: FDroidRepo): Long {
        val existing = repoDao.getByAddress(repo.address)
        return if (existing != null) existing.id
        else repoDao.insert(repo.toEntity())
    }

    override suspend fun remove(repo: FDroidRepo) {
        repoDao.getById(repo.id)?.let { repoDao.delete(it) }
    }

    override suspend fun setEnabled(id: Long, enabled: Boolean) {
        repoDao.setEnabled(id, enabled)
    }

    override suspend fun sync(repoId: Long): Result<Int> = runCatching {
        val repo = repoDao.getById(repoId) ?: error("Repo $repoId not found")
        val index = apiClient.fetchIndex(repo.address)

        val appEntities = index.apps.map { it.toAppEntity(repoId, repo.address) }
        val versionEntities = index.packages.flatMap { (_, pkgs) ->
            pkgs.map { it.toVersionEntity(repoId) }
        }

        appDao.replaceRepoIndex(repoId, appEntities, versionEntities)
        repoDao.updateSyncState(
            id = repoId,
            timestamp = System.currentTimeMillis(),
            appCount = appEntities.size
        )
        appEntities.size
    }

    override suspend fun syncAll(): Result<Unit> = runCatching {
        repoDao.observeEnabled().first().forEach { repo ->
            sync(repo.id).getOrThrow()
        }
    }

    // ── DTO → Entity mappers ──────────────────────────────────────────────────

    private fun AppDto.toAppEntity(repoId: Long, repoAddress: String): AppEntity {
        val base = repoAddress.trimEnd('/')
        val iconUrl = icon?.let { ic ->
            if (ic.startsWith("http")) ic else "$base/icons/$ic"
        }
        val phoneScreenshots = screenshots?.phone?.map { s ->
            "$base/en-US/phoneScreenshots/${s.name}"
        } ?: emptyList()

        return AppEntity(
            packageName = packageName,
            repoId = repoId,
            name = name,
            summary = summary,
            description = description,
            icon = iconUrl,
            featureGraphic = featureGraphic?.let { "$base/$it" },
            screenshots = phoneScreenshots,
            categories = categories,
            license = license,
            webSite = webSite,
            sourceCode = sourceCode,
            issueTracker = issueTracker,
            donate = donate,
            author = authorName,
            added = added,
            lastUpdated = lastUpdated,
            suggestedVersionCode = suggestedVersionCode
        )
    }

    private fun PackageDto.toVersionEntity(repoId: Long) = AppVersionEntity(
        packageName = packageName,
        repoId = repoId,
        versionName = versionName,
        versionCode = versionCode,
        apkName = apkName,
        hash = hash,
        hashType = hashType,
        size = size,
        minSdkVersion = minSdkVersion,
        targetSdkVersion = targetSdkVersion,
        sig = sig,
        added = added,
        changelog = changelog,
        permissions = permissions.mapNotNull { it.firstOrNull() }
    )
}
