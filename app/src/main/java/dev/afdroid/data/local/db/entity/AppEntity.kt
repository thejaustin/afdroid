package dev.afdroid.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import dev.afdroid.domain.model.App

@Entity(
    tableName = "apps",
    primaryKeys = ["packageName", "repoId"],
    foreignKeys = [
        ForeignKey(
            entity = RepoEntity::class,
            parentColumns = ["id"],
            childColumns = ["repoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("repoId"), Index("packageName"), Index("categories"), Index("lastUpdated")]
)
@TypeConverters(StringListConverter::class)
data class AppEntity(
    val packageName: String,
    val repoId: Long,
    val name: String,
    val summary: String,
    val description: String,
    val icon: String?,
    val featureGraphic: String?,
    val screenshots: List<String>,
    val categories: List<String>,
    val license: String,
    val webSite: String?,
    val sourceCode: String?,
    val issueTracker: String?,
    val donate: String?,
    val author: String?,
    val added: Long,
    val lastUpdated: Long,
    val suggestedVersionCode: Long
)

fun AppEntity.toDomain(installedVersionCode: Long = 0L) = App(
    packageName = packageName,
    repoId = repoId,
    name = name,
    summary = summary,
    description = description,
    icon = icon,
    featureGraphic = featureGraphic,
    screenshots = screenshots,
    categories = categories,
    license = license,
    webSite = webSite,
    sourceCode = sourceCode,
    issueTracker = issueTracker,
    donate = donate,
    author = author,
    added = added,
    lastUpdated = lastUpdated,
    suggestedVersionCode = suggestedVersionCode,
    installedVersionCode = installedVersionCode
)

class StringListConverter {
    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString("\u001F")

    @TypeConverter
    fun toList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split("\u001F")
}
