package dev.afdroid.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import dev.afdroid.domain.model.FDroidRepo

@Entity(tableName = "repos")
data class RepoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val address: String,
    val name: String,
    val description: String,
    val icon: String?,
    val fingerprint: String?,
    val enabled: Boolean,
    val official: Boolean,
    val lastSynced: Long,
    val appCount: Int
)

fun RepoEntity.toDomain() = FDroidRepo(
    id = id,
    address = address,
    name = name,
    description = description,
    icon = icon,
    fingerprint = fingerprint,
    enabled = enabled,
    official = official,
    lastSynced = lastSynced,
    appCount = appCount
)

fun FDroidRepo.toEntity() = RepoEntity(
    id = id,
    address = address,
    name = name,
    description = description,
    icon = icon,
    fingerprint = fingerprint,
    enabled = enabled,
    official = official,
    lastSynced = lastSynced,
    appCount = appCount
)
