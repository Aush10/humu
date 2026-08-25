package com.companion.sheets.domain.recorder

import com.companion.sheets.core.util.AppResult
import com.companion.sheets.domain.model.MergeResult
import com.companion.sheets.domain.model.MergeStrategy
import com.companion.sheets.domain.recorder.transpiler.AppsScriptTranspiler
import com.companion.sheets.domain.repository.ScriptManagementRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MacroDeployer @Inject constructor(
    private val transpiler: AppsScriptTranspiler,
    private val scriptRepository: ScriptManagementRepository
) {
    suspend fun deploySession(
        scriptId: String,
        session: RecordingSession,
        strategy: MergeStrategy = MergeStrategy.FunctionLevelMerge
    ): AppResult<MergeResult> {
        val jsCode = transpiler.transpile(session)
        return scriptRepository.injectMacro(
            scriptId = scriptId,
            rawJavaScript = jsCode,
            strategy = strategy
        )
    }
}