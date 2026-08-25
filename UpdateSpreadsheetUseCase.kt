package com.companion.sheets.domain.script

object CommandStripTemplates {

    val AUTO_TRIM_WHITESPACE = """
        /**
         * Trims all whitespace from text cells in the active sheet.
         */
        function companionTrimWhitespace() {
          const sheet = SpreadsheetApp.getActiveSheet();
          const range = sheet.getDataRange();
          const values = range.getValues();
          
          const cleaned = values.map(row => 
            row.map(cell => typeof cell === 'string' ? cell.trim() : cell)
          );
          
          range.setValues(cleaned);
          return { status: "SUCCESS", rowsProcessed: values.length };
        }
    """.trimIndent()

    val FREEZE_HEADER_AND_ZEBRA = """
        /**
         * Freezes row 1 and formats alternating row colors (Zebra stripes).
         */
        function companionApplyZebraAndFreeze() {
          const sheet = SpreadsheetApp.getActiveSheet();
          sheet.setFrozenRows(1);
          
          const range = sheet.getDataRange();
          range.applyRowBanding(SpreadsheetApp.BandingTheme.LIGHT_GREY, true, false);
          return { status: "SUCCESS" };
        }
    """.trimIndent()

    val BACKUP_SHEET_TO_SNAPSHOT = """
        /**
         * Duplicates the active sheet and timestamps the snapshot name.
         */
        function companionCreateTimestampSnapshot() {
          const ss = SpreadsheetApp.getActiveSpreadsheet();
          const active = ss.getActiveSheet();
          const timestamp = Utilities.formatDate(new Date(), Session.getScriptTimeZone(), "yyyy-MM-dd_HH-mm");
          const copy = active.copyTo(ss);
          copy.setName(active.getName() + "_Snapshot_" + timestamp);
          return { status: "SUCCESS", newSheetName: copy.getName() };
        }
    """.trimIndent()
}