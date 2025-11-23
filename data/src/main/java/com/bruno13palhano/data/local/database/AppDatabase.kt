package com.bruno13palhano.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bruno13palhano.data.local.dao.MaterialDao
import com.bruno13palhano.data.local.dao.ProjectDao
import com.bruno13palhano.data.local.entity.MaterialEntity
import com.bruno13palhano.data.local.entity.ProjectEntity

@Database(
    entities = [
        ProjectEntity::class,
        MaterialEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    abstract fun materialDao(): MaterialDao
}
