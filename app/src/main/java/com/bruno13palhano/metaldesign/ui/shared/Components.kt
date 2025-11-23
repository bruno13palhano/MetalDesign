package com.bruno13palhano.metaldesign.ui.shared

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun <T> VertMenu(
    items: Map<T, String>,
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    onItemClick: (key: T) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
    ) {
        items.forEach { item ->
            DropdownMenuItem(
                text = { Text(text = item.value) },
                onClick = {
                    onItemClick(item.key)
                    onDismissRequest()
                },
            )
        }
    }
}
