package dev.afdroid.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import dev.afdroid.data.local.db.entity.RepoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RepoDao {

    @Query("SELECT * FROM repos ORDER BY official DESC, name ASC")
    fun observeAll(): Flow<List<RepoEntity>>

    @Query("SELECT * FROM repos WHERE enabled = 1 ORDER BY official DESC, name ASC")
    fun observeEnabled(): Flow<List<RepoEntity>>

    @Query("SELECT * FROM repos WHERE id = :id")
    suspend fun getById(id: Long): RepoEntity?

    @Query("SELECT * FROM repos WHERE address = :address LIMIT 1")
    suspend fun getByAddress(address: String): RepoEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(repo: RepoEntity): Long

    @Update
    suspend fun update(repo: RepoEntity)

    @Delete
    suspend fun delete(repo: RepoEntity)

    @Query("UPDATE repos SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE repos SET lastSynced = :timestamp, appCount = :appCount WHERE id = :id")
    suspend fun updateSyncState(id: Long, timestamp: Long, appCount: Int)
}
