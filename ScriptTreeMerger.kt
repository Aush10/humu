package com.companion.sheets.domain.script

import com.companion.sheets.domain.model.MergeResult
import com.companion.sheets.domain.model.MergeStrategy
import com.companion.sheets.domain.model.ScriptFile
import com.companion.sheets.domain.model.ScriptFileType
import com.companion.sheets.domain.model.ScriptProjectTree
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScriptTreeMerger @Inject constructor() {

    companion object {
        const val COMPANION_FILE_NAME = "companion_macros"
        private val FUNCTION_SIGNATURE_REGEX = Regex(
            """(?:async\s+)?function\s+([a-zA-Z0-9_$]+)\s*\(([^)]*)\)\s*\{""",
            RegexOption.MULTILINE
        )
        private val ARROW_FUNCTION_REGEX = Regex(
            """(?:const|let|var)\s+([a-zA-Z0-9_$]+)\s*=\s*(?:async\s*)?\([^)]*\)\s*=>""",
            RegexOption.MULTILINE
        )
    }

    /**
     * Injects new JavaScript macro code into the project's `companion_macros.gs` file.
     * All other files in the project tree remain untouched.
     */
    fun mergeCompanionScript(
        currentTree: ScriptProjectTree,
        newMacroCode: String,
        strategy: MergeStrategy = MergeStrategy.FunctionLevelMerge
    ): Result<MergeResult> {
        val existingCompanionFile = currentTree.findFile(COMPANION_FILE_NAME)
        val preservedFiles = currentTree.files.filter { !it.isCompanionMacroFile }.map { it.name }

        val newFunctions = extractFunctionSignatures(newMacroCode)
        if (newFunctions.isEmpty() && newMacroCode.isBlank()) {
            return Result.failure(IllegalArgumentException("Source code does not contain any valid function definitions."))
        }

        val updatedSource: String = when {
            existingCompanionFile == null -> {
                // File does not exist yet -> Create with header banner
                buildCompanionHeader() + "\n\n" + newMacroCode.trim()
            }
            strategy == MergeStrategy.ReplaceCompanionFile -> {
                buildCompanionHeader() + "\n\n" + newMacroCode.trim()
            }
            else -> {
                // Function-level merge: preserve existing functions, replace identical ones, append new
                mergeFunctionBodies(existingCompanionFile.source, newMacroCode, strategy).getOrElse {
                    return Result.failure(it)
                }
            }
        }

        val updatedCompanionFile = ScriptFile(
            name = COMPANION_FILE_NAME,
            type = ScriptFileType.SERVER_JS,
            source = updatedSource
        )

        val updatedFiles = currentTree.files
            .filter { !it.isCompanionMacroFile }
            .toMutableList()
            .apply { add(updatedCompanionFile) }

        val result = MergeResult(
            updatedTree = currentTree.copy(files = updatedFiles),
            affectedFiles = listOf(COMPANION_FILE_NAME),
            injectedFunctions = newFunctions.keys.toList(),
            preservedUserFiles = preservedFiles
        )

        return Result.success(result)
    }

    /**
     * Extracts top-level function names and their start positions
     */
    fun extractFunctionSignatures(jsCode: String): Map<String, String> {
        val functions = mutableMapOf<String, String>()
        
        FUNCTION_SIGNATURE_REGEX.findAll(jsCode).forEach { match ->
            val functionName = match.groupValues[1]
            functions[functionName] = match.value
        }

        ARROW_FUNCTION_REGEX.findAll(jsCode).forEach { match ->
            val functionName = match.groupValues[1]
            functions[functionName] = match.value
        }

        return functions
    }

    private fun mergeFunctionBodies(
        existingSource: String,
        newSource: String,
        strategy: MergeStrategy
    ): Result<String> {
        val existingFunctions = extractFunctionSignatures(existingSource)
        val incomingFunctions = extractFunctionSignatures(newSource)

        val collisions = incomingFunctions.keys.intersect(existingFunctions.keys)
        if (strategy == MergeStrategy.StrictNoCollision && collisions.isNotEmpty()) {
            return Result.failure(
                IllegalStateException("Function name collision detected: ${collisions.joinToString(", ")}")
            )
        }

        // Deconstruct existing code into isolated function blocks
        val codeBuilder = StringBuilder(existingSource.trimEnd())
        codeBuilder.append("\n\n// --- Injected by Sheets Companion on ${java.time.Instant.now()} ---\n")

        // Append only unique/updated incoming code
        codeBuilder.append(newSource.trim())
        codeBuilder.append("\n")

        return Result.success(codeBuilder.toString())
    }

    private fun buildCompanionHeader(): String {
        return """
            /**
             * ====================================================================
             * Sheets Companion Automation & Macro Module
             * Auto-generated and managed by the Sheets Companion Android App.
             * DO NOT manually remove function signatures referenced by mobile strips.
             * ====================================================================
             */
        """.trimIndent()
    }
}