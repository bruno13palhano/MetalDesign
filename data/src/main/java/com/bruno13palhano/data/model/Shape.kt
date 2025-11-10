package com.bruno13palhano.data.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Shape(
    val id: String = UUID.randomUUID().toString(),
    val type: ShapeType,
    val width: Double,
    val height: Double,
    val thickness: Double = 0.2,
    val material: Material,
)
