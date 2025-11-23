package com.bruno13palhano.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
internal data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val jsonLayout: String,
    val createAt: Long,
)
