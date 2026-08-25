package com.companion.sheets.domain.recorder.model

import java.time.Instant

sealed interface RecordedAction {
    val id: String
    val timestamp: Instant
    val sheetName: String?

    data class SetRangeValues(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Instant = Instant.now(),
        override val sheetName: String?,
        val a1Range: String,
        val values: List<List<Any>>
    ) : RecordedAction

    data class SetFormula(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Instant = Instant.now(),
        override val sheetName: String?,
        val cellAddress: String, // e.g. "C1" or "TotalRange"
        val formula: String      // e.g. "=SUM(A1:B10)"
    ) : RecordedAction

    data class ClearRange(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Instant = Instant.now(),
        override val sheetName: String?,
        val a1Range: String,
        val clearType: ClearType = ClearType.CONTENTS_ONLY
    ) : RecordedAction

    data class FormatRange(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Instant = Instant.now(),
        override val sheetName: String?,
        val a1Range: String,
        val bold: Boolean? = null,
        val italic: Boolean? = null,
        val fontSize: Int? = null,
        val fontColorHex: String? = null,
        val backgroundColorHex: String? = null,
        val horizontalAlignment: Alignment? = null,
        val numberFormat: String? = null
    ) : RecordedAction

    data class SortRange(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Instant = Instant.now(),
        override val sheetName: String?,
        val a1Range: String,
        val columnPosition: Int, // 1-indexed for Sheets API
        val ascending: Boolean = true
    ) : RecordedAction

    data class AppendRow(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Instant = Instant.now(),
        override val sheetName: String?,
        val rowValues: List<Any>
    ) : RecordedAction
}

enum class ClearType {
    ALL,
    CONTENTS_ONLY,
    FORMAT_ONLY
}

enum class Alignment {
    LEFT,
    CENTER,
    RIGHT
}