package com.bruno13palhano.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Project(
    val id: String,
    val name: String,
    val shapes: List<Shape>,
    val createdAt: Long,
)
