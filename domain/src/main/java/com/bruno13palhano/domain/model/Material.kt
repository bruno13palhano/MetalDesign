package com.bruno13palhano.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Material(
    val id: String,
    val name: String,
    val pricePerKg: Double,
    val density: Double,
)
