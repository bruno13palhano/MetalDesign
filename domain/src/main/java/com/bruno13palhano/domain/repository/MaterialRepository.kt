package com.bruno13palhano.domain.repository

import com.bruno13palhano.domain.model.Material

interface MaterialRepository {
    suspend fun getAllMaterials(): List<Material>
    suspend fun insertMaterial(material: Material)
    suspend fun updateMaterial(material: Material)
    suspend fun deleteMaterial(id: String)
}