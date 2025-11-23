package com.bruno13palhano.data.model

import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
data class Shape(
    val id: String = UUID.randomUUID().toString(),
    val type: ShapeType,
    val startX: Double = 0.0,
    val startY: Double = 0.0,
    val endX: Double = 0.0,
    val endY: Double = 0.0,
    val width: Double,
    val height: Double,
    val thickness: Double = 0.2,
    val material: Material,
    val pathPoints: List<Pair<Double, Double>> = emptyList(),
)
