package dev.afdroid.data.local.db.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import dev.afdroid.data.local.db.entity.AppEntity
import dev.afdroid.data.local.db.entity.AppVersionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // ── Apps ──────────────────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApps(apps: List<AppEntity>)

    @Query("SELECT * FROM apps WHERE packageName = :pkg AND repoId = :repoId")
    suspend fun getApp(pkg: String, repoId: Long): AppEntity?

    @Query("""
        SELECT * FROM apps
        WHERE (:repoId IS NULL OR repoId = :repoId)
        ORDER BY lastUpdated DESC
    """)
    fun pagingByDate(repoId: Long?): PagingSource<Int, AppEntity>

    @Query("""
        SELECT * FROM apps
        WHERE (:category IS NULL OR categories LIKE '%' || :category || '%')
          AND (:repoId IS NULL OR repoId = :repoId)
        ORDER BY lastUpdated DESC
    """)
    fun pagingByCategory(category: String?, repoId: Long?): PagingSource<Int, AppEntity>

    @Query("""
        SELECT * FROM apps
        WHERE (name LIKE '%' || :query || '%' OR summary LIKE '%' || :query || '%' OR packageName LIKE '%' || :query || '%')
        ORDER BY
            CASE WHEN name LIKE :query || '%' THEN 0 ELSE 1 END,
            lastUpdated DESC
    """)
    fun pagingSearch(query: String): PagingSource<Int, AppEntity>

    @Query("SELECT DISTINCT categories FROM apps")
    fun observeCategories(): Flow<List<String>>

    @Query("SELECT * FROM apps WHERE lastUpdated > :since ORDER BY lastUpdated DESC LIMIT :limit")
    suspend fun getRecentlyUpdated(since: Long, limit: Int = 20): List<AppEntity>

    @Query("SELECT * FROM apps WHERE packageName = :pkg ORDER BY repoId LIMIT 1")
    suspend fun getAppByPackage(pkg: String): AppEntity?

    @Query("DELETE FROM apps WHERE repoId = :repoId")
    suspend fun deleteByRepo(repoId: Long)

    // ── Versions ──────────────────────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVersions(versions: List<AppVersionEntity>)

    @Query("""
        SELECT * FROM app_versions
        WHERE packageName = :pkg AND repoId = :repoId
        ORDER BY versionCode DESC
    """)
    suspend fun getVersions(pkg: String, repoId: Long): List<AppVersionEntity>

    @Query("""
        SELECT * FROM app_versions
        WHERE packageName = :pkg AND repoId = :repoId AND versionCode = :code
    """)
    suspend fun getVersion(pkg: String, repoId: Long, code: Long): AppVersionEntity?

    @Query("DELETE FROM app_versions WHERE packageName = :pkg AND repoId = :repoId")
    suspend fun deleteVersions(pkg: String, repoId: Long)

    @Transaction
    suspend fun replaceRepoIndex(repoId: Long, apps: List<AppEntity>, versions: List<AppVersionEntity>) {
        deleteByRepo(repoId)
        upsertApps(apps)
        upsertVersions(versions)
    }
}
