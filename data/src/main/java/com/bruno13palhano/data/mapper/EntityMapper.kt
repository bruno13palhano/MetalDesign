package com.bruno13palhano.data.mapper

import com.bruno13palhano.data.local.entity.ProjectEntity
import com.bruno13palhano.domain.model.Project
import kotlinx.serialization.json.Json

internal object EntityMapper {
    private val json = Json { prettyPrint = true }

    fun toDomain(entity: ProjectEntity): Project =
        Project(
            id = entity.id,
            name = entity.name,
            shapes = json.decodeFromString(entity.jsonLayout),
            createdAt = entity.createAt,
        )

    fun fromDomain(project: Project): ProjectEntity =
        ProjectEntity(
            id = project.id,
            name = project.name,
            jsonLayout = json.encodeToString(project.shapes),
            createAt = project.createdAt,
        )
}