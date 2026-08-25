package com.companion.sheets.data.remote.dto.sheets

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SpreadsheetDto(
    @Json(name = "spreadsheetId") val spreadsheetId: String,
    @Json(name = "properties") val properties: SpreadsheetPropertiesDto?,
    @Json(name = "sheets") val sheets: List<SheetDto>? = emptyList(),
    @Json(name = "namedRanges") val namedRanges: List<NamedRangeDto>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpreadsheetPropertiesDto(
    @Json(name = "title") val title: String,
    @Json(name = "locale") val locale: String?,
    @Json(name = "timeZone") val timeZone: String?
)

@JsonClass(generateAdapter = true)
data class SheetDto(
    @Json(name = "properties") val properties: SheetPropertiesDto
)

@JsonClass(generateAdapter = true)
data class SheetPropertiesDto(
    @Json(name = "sheetId") val sheetId: Int,
    @Json(name = "title") val title: String,
    @Json(name = "index") val index: Int,
    @Json(name = "gridProperties") val gridProperties: GridPropertiesDto?
)

@JsonClass(generateAdapter = true)
data class GridPropertiesDto(
    @Json(name = "rowCount") val rowCount: Int?,
    @Json(name = "columnCount") val columnCount: Int?,
    @Json(name = "frozenRowCount") val frozenRowCount: Int?,
    @Json(name = "frozenColumnCount") val frozenColumnCount: Int?
)

@JsonClass(generateAdapter = true)
data class ValueRangeDto(
    @Json(name = "range") val range: String,
    @Json(name = "majorDimension") val majorDimension: String = "ROWS",
    @Json(name = "values") val values: List<List<Any>> = emptyList()
)

@JsonClass(generateAdapter = true)
data class UpdateValuesResponseDto(
    @Json(name = "spreadsheetId") val spreadsheetId: String,
    @Json(name = "updatedRange") val updatedRange: String,
    @Json(name = "updatedRows") val updatedRows: Int,
    @Json(name = "updatedColumns") val updatedColumns: Int,
    @Json(name = "updatedCells") val updatedCells: Int
)

@JsonClass(generateAdapter = true)
data class BatchUpdateValuesRequestDto(
    @Json(name = "valueInputOption") val valueInputOption: String = "USER_ENTERED",
    @Json(name = "data") val data: List<ValueRangeDto>
)

@JsonClass(generateAdapter = true)
data class BatchUpdateValuesResponseDto(
    @Json(name = "spreadsheetId") val spreadsheetId: String,
    @Json(name = "totalUpdatedCells") val totalUpdatedCells: Int
)

@JsonClass(generateAdapter = true)
data class BatchUpdateSpreadsheetRequestDto(
    @Json(name = "requests") val requests: List<Map<String, Any>>,
    @Json(name = "includeSpreadsheetInResponse") val includeSpreadsheetInResponse: Boolean = false
)

@JsonClass(generateAdapter = true)
data class BatchUpdateSpreadsheetResponseDto(
    @Json(name = "spreadsheetId") val spreadsheetId: String,
    @Json(name = "replies") val replies: List<Map<String, Any>>?
)

@JsonClass(generateAdapter = true)
data class NamedRangeDto(
    @Json(name = "namedRangeId") val namedRangeId: String?,
    @Json(name = "name") val name: String,
    @Json(name = "range") val range: GridRangeDto
)

@JsonClass(generateAdapter = true)
data class GridRangeDto(
    @Json(name = "sheetId") val sheetId: Int,
    @Json(name = "startRowIndex") val startRowIndex: Int?,
    @Json(name = "endRowIndex") val endRowIndex: Int?,
    @Json(name = "startColumnIndex") val startColumnIndex: Int?,
    @Json(name = "endColumnIndex") val endColumnIndex: Int?
)