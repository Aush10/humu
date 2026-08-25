package com.companion.sheets.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.companion.sheets.domain.recorder.model.Alignment as CellAlignment

data class FormattingState(
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val alignment: CellAlignment = CellAlignment.LEFT,
    val backgroundColor: String = "#FFFFFF",
    val textColor: String = "#000000"
)

@Composable
fun BatchFormattingPalette(
    selectedRange: String,
    onRangeChange: (String) -> Unit,
    formatState: FormattingState,
    onApplyFormat: (FormattingState) -> Unit,
    onClearRange: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Range Input Selector & Clear Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = selectedRange,
                    onValueChange = onRangeChange,
                    label = { Text("Active Range (A1 Notation)") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )

                FilledTonalIconButton(
                    onClick = onClearRange,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear Range",
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Quick Formatting Action Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Style Toggles
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledIconToggleButton(
                        checked = formatState.isBold,
                        onCheckedChange = { onApplyFormat(formatState.copy(isBold = it)) },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.FormatBold, contentDescription = "Bold")
                    }

                    FilledIconToggleButton(
                        checked = formatState.isItalic,
                        onCheckedChange = { onApplyFormat(formatState.copy(isItalic = it)) },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.FormatItalic, contentDescription = "Italic")
                    }
                }

                // Alignment Group
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { onApplyFormat(formatState.copy(alignment = CellAlignment.LEFT)) }) {
                        Icon(Icons.Default.FormatAlignLeft, contentDescription = "Left")
                    }
                    IconButton(onClick = { onApplyFormat(formatState.copy(alignment = CellAlignment.CENTER)) }) {
                        Icon(Icons.Default.FormatAlignCenter, contentDescription = "Center")
                    }
                    IconButton(onClick = { onApplyFormat(formatState.copy(alignment = CellAlignment.RIGHT)) }) {
                        Icon(Icons.Default.FormatAlignRight, contentDescription = "Right")
                    }
                }

                // Preset Palette Swatches
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val colors = listOf("#FFFFFF", "#F3F4F6", "#FEF3C7", "#DCFCE7", "#E0E7FF")
                    colors.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                                .clickable { onApplyFormat(formatState.copy(backgroundColor = hex)) }
                        )
                    }
                }
            }
        }
    }
}