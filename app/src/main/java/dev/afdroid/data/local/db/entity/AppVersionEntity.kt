package dev.afdroid.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.TypeConverters
import dev.afdroid.domain.model.AppVersion

@Entity(
    tableName = "app_versions",
    primaryKeys = ["packageName", "repoId", "versionCode"],
    foreignKeys = [
        ForeignKey(
            entity = RepoEntity::class,
            parentColumns = ["id"],
            childColumns = ["repoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("packageName", "repoId")]
)
@TypeConverters(StringListConverter::class)
data class AppVersionEntity(
    val packageName: String,
    val repoId: Long,
    val versionName: String,
    val versionCode: Long,
    val apkName: String,
    val hash: String,
    val hashType: String,
    val size: Long,
    val minSdkVersion: Int,
    val targetSdkVersion: Int,
    val sig: String?,
    val added: Long,
    val changelog: String?,
    val permissions: List<String>
)

fun AppVersionEntity.toDomain() = AppVersion(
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
    permissions = permissions
)
