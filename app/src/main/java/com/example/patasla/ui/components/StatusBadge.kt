package com.example.patasla.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.patasla.util.PetStatus

@Composable
fun StatusBadge(value: String?) {
    val status = PetStatus.fromApi(value)
    val colors = MaterialTheme.colorScheme
    val (background, foreground) = when (status) {
        PetStatus.AVAILABLE -> colors.primaryContainer to colors.primary
        PetStatus.PENDING -> colors.tertiaryContainer to colors.onTertiaryContainer
        else -> colors.outlineVariant to colors.onSurface
    }
    Surface(shape = CircleShape, color = background, contentColor = foreground) {
        Text(
            status?.label ?: "Situação não informada",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}
