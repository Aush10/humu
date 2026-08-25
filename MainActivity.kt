package com.companion.sheets.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.companion.sheets.ui.components.*
import com.companion.sheets.ui.viewmodel.WorkspaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceScreen(
    viewModel: WorkspaceViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.TableChart, contentDescription = null)
                        Text("Sheets Companion")
                    }
                },
                actions = {
                    OfflineSyncBadge(
                        pendingCount = state.pendingOfflineCount,
                        syncState = state.syncState,
                        onManualSync = { viewModel.triggerManualSync() }
                    )
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            ActionRecorderDock(
                session = state.recordingSession,
                onStartRecording = { viewModel.startRecording(it) },
                onPauseRecording = { viewModel.pauseRecording() },
                onResumeRecording = { viewModel.resumeRecording() },
                onStopAndDeploy = { viewModel.stopAndDeploy() },
                onUndoAction = { viewModel.undoLastAction() },
                onDiscard = { viewModel.startRecording("dismiss") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = 80.dp), // Space for floating dock
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. One-Tap Command Strip Bar
            CommandStripBar(
                commands = state.commands,
                onCommandClick = { viewModel.executeCommand(it) }
            )

            HorizontalDivider()

            // 2. Interactive Workspace & Formatting Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "SHEET EDITING & FORMATTING",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )

                BatchFormattingPalette(
                    selectedRange = state.activeRange,
                    onRangeChange = { viewModel.updateRange(it) },
                    formatState = state.formatting,
                    onApplyFormat = { viewModel.applyFormatting(it) },
                    onClearRange = { viewModel.clearActiveRange() }
                )
            }
        }
    }
}