package com.companion.sheets.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.companion.sheets.core.util.AppResult
import com.companion.sheets.domain.engine.DirectSheetsEngine
import com.companion.sheets.domain.engine.ExecutionRequest
import com.companion.sheets.domain.engine.MacroScriptEngine
import com.companion.sheets.domain.recorder.ActionRecorder
import com.companion.sheets.domain.recorder.MacroDeployer
import com.companion.sheets.domain.recorder.RecordingSession
import com.companion.sheets.domain.recorder.model.ClearType
import com.companion.sheets.domain.recorder.model.RecordedAction
import com.companion.sheets.domain.repository.OfflineQueueRepository
import com.companion.sheets.domain.script.CommandStripTemplates
import com.companion.sheets.ui.components.CommandStripItem
import com.companion.sheets.ui.components.FormattingState
import com.companion.sheets.ui.components.SyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

data class WorkspaceUiState(
    val activeSpreadsheetId: String = "1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs74OgvE2upms",
    val activeScriptId: String = "AKfycbx_placeholder_script_id",
    val activeRange: String = "A1:D10",
    val syncState: SyncState = SyncState.SYNCED,
    val pendingOfflineCount: Int = 0,
    val commands: List<CommandStripItem> = emptyList(),
    val formatting: FormattingState = FormattingState(),
    val recordingSession: RecordingSession? = null,
    val snackbarMessage: String? = null
)

@HiltViewModel
class WorkspaceViewModel @Inject constructor(
    private val directEngine: DirectSheetsEngine,
    private val macroEngine: MacroScriptEngine,
    private val actionRecorder: ActionRecorder,
    private val macroDeployer: MacroDeployer,
    private val offlineQueueRepository: OfflineQueueRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        WorkspaceUiState(
            commands = listOf(
                CommandStripItem("1", "Trim Whitespace", "Clean trailing spaces", Icons.Default.ContentCut, "companionTrimWhitespace"),
                CommandStripItem("2", "Zebra & Freeze", "Freeze header & alternate row colors", Icons.Default.TableRows, "companionApplyZebraAndFreeze"),
                CommandStripItem("3", "Backup Snapshot", "Timestamp copy of active sheet", Icons.Default.Backup, "companionCreateTimestampSnapshot")
            )
        )
    )
    val uiState: StateFlow<WorkspaceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            actionRecorder.session.collect { session ->
                _uiState.update { it.copy(recordingSession = session) }
            }
        }
        viewModelScope.launch {
            offlineQueueRepository.observePendingCount().collect { count ->
                _uiState.update {
                    it.copy(
                        pendingOfflineCount = count,
                        syncState = if (count > 0) SyncState.OFFLINE_QUEUED else SyncState.SYNCED
                    )
                }
            }
        }
    }

    fun updateRange(range: String) {
        _uiState.update { it.copy(activeRange = range) }
    }

    fun executeCommand(command: CommandStripItem) {
        viewModelScope.launch {
            setCommandExecuting(command.id, true)
            val result = macroEngine.execute(
                ExecutionRequest.MacroExecution(
                    scriptId = _uiState.value.activeScriptId,
                    functionName = command.macroFunction
                )
            )
            setCommandExecuting(command.id, false)
            when (result) {
                is AppResult.Success -> showMessage("Executed: ${command.title}")
                is AppResult.Error -> {
                    offlineQueueRepository.enqueueMacroRun(
                        spreadsheetId = _uiState.value.activeSpreadsheetId,
                        scriptId = _uiState.value.activeScriptId,
                        functionName = command.macroFunction,
                        params = emptyList()
                    )
                    showMessage("Queued '${command.title}' for offline sync")
                }
            }
        }
    }

    fun applyFormatting(format: FormattingState) {
        _uiState.update { it.copy(formatting = format) }
        val range = _uiState.value.activeRange

        actionRecorder.recordAction(
            RecordedAction.FormatRange(
                sheetName = null,
                a1Range = range,
                bold = format.isBold,
                italic = format.isItalic,
                backgroundColorHex = format.backgroundColor,
                horizontalAlignment = format.alignment
            )
        )
        showMessage("Formatting applied to $range")
    }

    fun clearActiveRange() {
        val range = _uiState.value.activeRange
        actionRecorder.recordAction(
            RecordedAction.ClearRange(
                sheetName = null,
                a1Range = range,
                clearType = ClearType.CONTENTS_ONLY
            )
        )
        showMessage("Cleared range $range")
    }

    // Recorder Session Controls
    fun startRecording(name: String) = actionRecorder.startSession(name)
    fun pauseRecording() = actionRecorder.pause()
    fun resumeRecording() = actionRecorder.resume()
    fun undoLastAction() { actionRecorder.undoLastAction() }

    fun stopAndDeploy() {
        val session = actionRecorder.stopSession() ?: return
        viewModelScope.launch {
            val deployResult = macroDeployer.deploySession(_uiState.value.activeScriptId, session)
            when (deployResult) {
                is AppResult.Success -> {
                    showMessage("Macro '${session.macroName}' successfully deployed to Apps Script!")
                    actionRecorder.reset()
                }
                is AppResult.Error -> showMessage("Deploy failed: ${deployResult.exception.message}")
            }
        }
    }

    fun triggerManualSync() = offlineQueueRepository.triggerImmediateSync()
    fun dismissMessage() { _uiState.update { it.copy(snackbarMessage = null) } }

    private fun setCommandExecuting(id: String, executing: Boolean) {
        _uiState.update { state ->
            state.copy(commands = state.commands.map { if (it.id == id) it.copy(isExecuting = executing) else it })
        }
    }

    private fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }
}