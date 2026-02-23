package dev.afdroid.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.afdroid.data.local.db.dao.AppDao
import dev.afdroid.data.local.db.dao.RepoDao
import dev.afdroid.data.local.db.entity.AppEntity
import dev.afdroid.data.local.db.entity.AppVersionEntity
import dev.afdroid.data.local.db.entity.RepoEntity
import dev.afdroid.data.local.db.entity.StringListConverter

@Database(
    entities = [
        RepoEntity::class,
        AppEntity::class,
        AppVersionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(StringListConverter::class)
abstract class AfdroidDatabase : RoomDatabase() {
    abstract fun repoDao(): RepoDao
    abstract fun appDao(): AppDao

    companion object {
        const val DATABASE_NAME = "afdroid.db"
    }
}
