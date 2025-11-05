package com.bruno13palhano.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "materials")
internal data class MaterialEntity(
    @PrimaryKey val id: String,
    val name: String,
    val pricePerKg: Double,
    val density: Double,
)
