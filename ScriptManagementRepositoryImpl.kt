package com.companion.sheets.data.repository

import com.companion.sheets.core.util.AppResult
import com.companion.sheets.data.remote.api.AppsScriptApi
import com.companion.sheets.data.remote.api.GoogleDriveApi
import com.companion.sheets.data.remote.dto.script.ProjectContentDto
import com.companion.sheets.data.remote.dto.script.ScriptFileDto
import com.companion.sheets.domain.model.MergeResult
import com.companion.sheets.domain.model.MergeStrategy
import com.companion.sheets.domain.model.ScriptFile
import com.companion.sheets.domain.model.ScriptFileType
import com.companion.sheets.domain.model.ScriptProjectTree
import com.companion.sheets.domain.repository.ScriptManagementRepository
import com.companion.sheets.domain.script.ScriptTreeMerger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScriptManagementRepositoryImpl @Inject constructor(
    private val scriptApi: AppsScriptApi,
    private val driveApi: GoogleDriveApi,
    private val treeMerger: ScriptTreeMerger
) : ScriptManagementRepository {

    override suspend fun discoverBoundScript(spreadsheetId: String): AppResult<String> =
        withContext(Dispatchers.IO) {
            try {
                // Find Google Apps Script files where parent is the container folder or linked to the spreadsheet
                val query = "mimeType = 'application/vnd.google-apps.script' and trashed = false"
                val response = driveApi.searchFiles(query = query, pageSize = 10)

                if (response.isSuccessful && response.body() != null) {
                    val files = response.body()!!.files
                    // Pick the bound script or default to the first associated script
                    val target = files.firstOrNull { it.parents?.contains(spreadsheetId) == true }
                        ?: files.firstOrNull()
                        ?: return@withContext AppResult.Error(
                            NoSuchElementException("No bound Apps Script project found for spreadsheet $spreadsheetId")
                        )
                    AppResult.Success(target.id)
                } else {
                    AppResult.Error(
                        RuntimeException("Failed to search Drive files: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                AppResult.Error(e)
            }
        }

    override suspend fun getProjectTree(scriptId: String): AppResult<ScriptProjectTree> =
        withContext(Dispatchers.IO) {
            try {
                val response = scriptApi.getProjectContent(scriptId)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val domainFiles = body.files.map { dto ->
                        ScriptFile(
                            name = dto.name,
                            type = when (dto.type.uppercase()) {
                                "SERVER_JS" -> ScriptFileType.SERVER_JS
                                "JSON" -> ScriptFileType.JSON
                                else -> ScriptFileType.HTML
                            },
                            source = dto.source,
                            createTime = dto.createTime,
                            updateTime = dto.updateTime
                        )
                    }
                    AppResult.Success(ScriptProjectTree(scriptId = scriptId, files = domainFiles))
                } else {
                    AppResult.Error(
                        RuntimeException("Failed to fetch script tree: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                AppResult.Error(e)
            }
        }

    override suspend fun injectMacro(
        scriptId: String,
        rawJavaScript: String,
        strategy: MergeStrategy
    ): AppResult<MergeResult> = withContext(Dispatchers.IO) {
        // 1. Fetch live remote script tree
        val currentTreeResult = getProjectTree(scriptId)
        if (currentTreeResult !is AppResult.Success) {
            return@withContext AppResult.Error(
                (currentTreeResult as AppResult.Error).exception
            )
        }

        // 2. Perform safe tree merge
        val currentTree = currentTreeResult.data
        val mergeResult = treeMerger.mergeCompanionScript(currentTree, rawJavaScript, strategy)
            .getOrElse { return@withContext AppResult.Error(it) }

        // 3. Push modified project tree back to Google Apps Script cloud
        val pushResult = pushProjectTree(mergeResult.updatedTree)
        if (pushResult is AppResult.Success) {
            AppResult.Success(mergeResult)
        } else {
            AppResult.Error((pushResult as AppResult.Error).exception)
        }
    }

    override suspend fun pushProjectTree(tree: ScriptProjectTree): AppResult<ScriptProjectTree> =
        withContext(Dispatchers.IO) {
            try {
                val dtoList = tree.files.map { file ->
                    ScriptFileDto(
                        name = file.name,
                        type = when (file.type) {
                            ScriptFileType.SERVER_JS -> "SERVER_JS"
                            ScriptFileType.JSON -> "JSON"
                            ScriptFileType.HTML -> "HTML"
                        },
                        source = file.source
                    )
                }

                val payload = ProjectContentDto(scriptId = tree.scriptId, files = dtoList)
                val response = scriptApi.updateProjectContent(tree.scriptId, payload)

                if (response.isSuccessful && response.body() != null) {
                    AppResult.Success(tree)
                } else {
                    AppResult.Error(
                        RuntimeException("Failed to push script update: ${response.code()} ${response.message()}")
                    )
                }
            } catch (e: Exception) {
                AppResult.Error(e)
            }
        }
}