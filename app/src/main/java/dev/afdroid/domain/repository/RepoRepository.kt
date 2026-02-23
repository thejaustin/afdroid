package dev.afdroid.domain.repository

import dev.afdroid.domain.model.FDroidRepo
import kotlinx.coroutines.flow.Flow

interface RepoRepository {
    fun observeAll(): Flow<List<FDroidRepo>>
    fun observeEnabled(): Flow<List<FDroidRepo>>
    suspend fun add(repo: FDroidRepo): Long
    suspend fun remove(repo: FDroidRepo)
    suspend fun setEnabled(id: Long, enabled: Boolean)
    suspend fun sync(repoId: Long): Result<Int>
    suspend fun syncAll(): Result<Unit>
}
