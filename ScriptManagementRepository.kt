package com.companion.sheets.domain.repository

import com.companion.sheets.core.util.AppResult
import com.companion.sheets.domain.model.MergeResult
import com.companion.sheets.domain.model.MergeStrategy
import com.companion.sheets.domain.model.ScriptProjectTree

interface ScriptManagementRepository {
    suspend fun discoverBoundScript(spreadsheetId: String): AppResult<String>
    suspend fun getProjectTree(scriptId: String): AppResult<ScriptProjectTree>
    suspend fun injectMacro(
        scriptId: String,
        rawJavaScript: String,
        strategy: MergeStrategy = MergeStrategy.FunctionLevelMerge
    ): AppResult<MergeResult>
    suspend fun pushProjectTree(tree: ScriptProjectTree): AppResult<ScriptProjectTree>
}