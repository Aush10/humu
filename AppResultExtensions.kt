package com.companion.sheets.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import com.companion.sheets.domain.recorder.RecordingSession
import com.companion.sheets.domain.recorder.RecordingState

@Composable
fun ActionRecorderDock(
    session: RecordingSession?,
    onStartRecording: (String) -> Unit,
    onPauseRecording: () -> Unit,
    onResumeRecording: () -> Unit,
    onStopAndDeploy: () -> Unit,
    onUndoAction: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var macroNameInput by remember { mutableStateOf("myMobileMacro") }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("New Macro Recording") },
            text = {
                OutlinedTextField(
                    value = macroNameInput,
                    onValueChange = { macroNameInput = it },
                    label = { Text("Function Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showNameDialog = false
                    onStartRecording(macroNameInput)
                }) { Text("Record") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 8.dp,
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
        shadowElevation = 6.dp
    ) {
        AnimatedContent(
            targetState = session?.state ?: RecordingState.IDLE,
            label = "dock_state"
        ) { state ->
            when (state) {
                RecordingState.IDLE -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Macro Recorder",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Record mobile actions into deployable .gs script",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }

                        FilledIconButton(
                            onClick = { showNameDialog = true },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Default.FiberManualRecord, contentDescription = "Start Recording")
                        }
                    }
                }

                RecordingState.RECORDING, RecordingState.PAUSED -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state == RecordingState.RECORDING) Color.Red else Color.Gray
                                    )
                            )
                            Column {
                                Text(
                                    text = session?.macroName ?: "Recording...",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    text = "${session?.actionCount ?: 0} actions recorded",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = onUndoAction, enabled = (session?.actionCount ?: 0) > 0) {
                                Icon(Icons.Default.Undo, contentDescription = "Undo")
                            }

                            if (state == RecordingState.RECORDING) {
                                IconButton(onClick = onPauseRecording) {
                                    Icon(Icons.Default.Pause, contentDescription = "Pause")
                                }
                            } else {
                                IconButton(onClick = onResumeRecording) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Resume")
                                }
                            }

                            Button(
                                onClick = onStopAndDeploy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Deploy")
                            }
                        }
                    }
                }

                RecordingState.STOPPED -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Transpiled and ready to deploy.", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = onDiscard) { Text("Dismiss") }
                    }
                }
            }
        }
    }
}