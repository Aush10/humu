domain/engine/
├── ExecutionEngine.kt        // Strategy interface
├── DirectSheetsEngine.kt     // Fast Sheets API v4 execution (reads, batch updates, validation)
└── MacroScriptEngine.kt      // Remote Apps Script function execution (`scripts.run`)