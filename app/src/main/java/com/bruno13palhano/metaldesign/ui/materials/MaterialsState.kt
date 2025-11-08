package com.bruno13palhano.metaldesign.ui.materials

import androidx.compose.runtime.Immutable
import com.bruno13palhano.domain.model.Material

@Immutable
data class MaterialsState(
    val materials: List<Material> = emptyList()
)

@Immutable
sealed interface MaterialsEvent {
    data object Load : MaterialsEvent
    data class Add(val material: Material) : MaterialsEvent
    data class Delete(val id: String) : MaterialsEvent
}