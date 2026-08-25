package com.companion.sheets.domain.recorder

import com.companion.sheets.domain.recorder.model.RecordedAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

enum class RecordingState {
    IDLE,
    RECORDING,
    PAUSED,
    STOPPED
}

data class RecordingSession(
    val sessionId: String,
    val macroName: String,
    val description: String?,
    val startTime: Instant,
    val actions: List<RecordedAction> = emptyList(),
    val state: RecordingState = RecordingState.IDLE
) {
    val actionCount: Int get() = actions.size
    val isRecording: Boolean get() = state == RecordingState.RECORDING
}

@Singleton
class ActionRecorder @Inject constructor() {

    private val _session = MutableStateFlow<RecordingSession?>(null)
    val session: StateFlow<RecordingSession?> = _session.asStateFlow()

    private val undoStack = ArrayDeque<RecordedAction>()

    fun startSession(macroName: String, description: String? = null): RecordingSession {
        val sanitizedName = sanitizeMacroName(macroName)
        val newSession = RecordingSession(
            sessionId = java.util.UUID.randomUUID().toString(),
            macroName = sanitizedName,
            description = description,
            startTime = Instant.now(),
            state = RecordingState.RECORDING
        )
        undoStack.clear()
        _session.value = newSession
        return newSession
    }

    fun pause() {
        _session.value = _session.value?.copy(state = RecordingState.PAUSED)
    }

    fun resume() {
        _session.value = _session.value?.copy(state = RecordingState.RECORDING)
    }

    fun recordAction(action: RecordedAction) {
        val current = _session.value ?: return
        if (current.state != RecordingState.RECORDING) return

        val updatedActions = current.actions + action
        undoStack.clear()
        _session.value = current.copy(actions = updatedActions)
    }

    fun undoLastAction(): RecordedAction? {
        val current = _session.value ?: return null
        if (current.actions.isEmpty()) return null

        val lastAction = current.actions.last()
        undoStack.addLast(lastAction)
        val remainingActions = current.actions.dropLast(1)
        _session.value = current.copy(actions = remainingActions)
        return lastAction
    }

    fun redoAction(): RecordedAction? {
        val current = _session.value ?: return null
        if (undoStack.isEmpty()) return null

        val restoredAction = undoStack.removeLast()
        _session.value = current.copy(actions = current.actions + restoredAction)
        return restoredAction
    }

    fun removeAction(actionId: String) {
        val current = _session.value ?: return
        _session.value = current.copy(actions = current.actions.filter { it.id != actionId })
    }

    fun stopSession(): RecordingSession? {
        val current = _session.value ?: return null
        val stopped = current.copy(state = RecordingState.STOPPED)
        _session.value = stopped
        return stopped
    }

    fun reset() {
        undoStack.clear()
        _session.value = null
    }

    private fun sanitizeMacroName(rawName: String): String {
        val cleaned = rawName.replace(Regex("[^a-zA-Z0-9_]"), "")
        return when {
            cleaned.isBlank() -> "recordedMobileMacro_${System.currentTimeMillis()}"
            cleaned.first().isDigit() -> "macro_$cleaned"
            else -> cleaned
        }
    }
}