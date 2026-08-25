package com.companion.sheets.domain.model

enum class ScriptFileType {
    SERVER_JS,
    JSON,
    HTML
}

data class ScriptFile(
    val name: String,
    val type: ScriptFileType,
    val source: String,
    val createTime: String? = null,
    val updateTime: String? = null
) {
    val isCompanionMacroFile: Boolean
        get() = name.equals("companion_macros", ignoreCase = true) || name.equals("companion_macros.gs", ignoreCase = true)
}

data class ScriptProjectTree(
    val scriptId: String,
    val files: List<ScriptFile>
) {
    fun findFile(name: String): ScriptFile? =
        files.firstOrNull { it.name.equals(name.removeSuffix(".gs"), ignoreCase = true) }
        
    val manifest: ScriptFile?
        get() = files.firstOrNull { it.name == "appsscript" && it.type == ScriptFileType.JSON }
}

sealed interface MergeStrategy {
    /** Append or replace individual functions inside companion_macros.gs without touching user files */
    data object FunctionLevelMerge : MergeStrategy

    /** Overwrite only companion_macros.gs file entirely */
    data object ReplaceCompanionFile : MergeStrategy

    /** Strict merge: errors if a function signature collides */
    data object StrictNoCollision : MergeStrategy
}

data class MergeResult(
    val updatedTree: ScriptProjectTree,
    val affectedFiles: List<String>,
    val injectedFunctions: List<String>,
    val preservedUserFiles: List<String>
)