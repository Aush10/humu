[Uploading README_EXECUTION_ENGINE.txt…]()
domain/engine/
├── ExecutionEngine.kt        // Strategy interface
├── DirectSheetsEngine.kt     // Fast Sheets API v4 execution (reads, batch updates, validation)
└── MacroScriptEngine.kt      // Remote Apps Script function execution (`scripts.run`)
data/
├── remote/api/GoogleDriveApi.kt            // Discovers bound container scripts
└── repository/ScriptManagementRepositoryImpl.kt
domain/
├── model/ScriptModels.kt                   // ScriptFile, ProjectTree, MergeConflict
├── script/
│   ├── ScriptTreeMerger.kt                 // Non-destructive function-level merge engine
│   └── BoundScriptDiscoverer.kt            // Drive API v3 container bound project finder
└── repository/ScriptManagementRepository.kt // Repository contract
data/local/
├── AppDatabase.kt                         // Type-safe Room Database
├── entity/OfflineActionEntity.kt          // Queued mutation records & status
├── dao/OfflineActionDao.kt                // FIFO queue query & batch updates
└── repository/OfflineQueueRepositoryImpl.kt // Enqueue, cancel, & status flows
worker/
└── OfflineSyncWorker.kt                   // CoroutineWorker processing pending jobs sequentially
[versions]
agp = "8.8.0"
kotlin = "2.1.0"
ksp = "2.1.0-1.0.29"
compose-bom = "2025.02.00"
coroutines = "1.10.1"
retrofit = "2.11.0"
okhttp = "4.12.0"
room = "2.6.1"
workmanager = "2.10.0"
hilt = "2.55"
hilt-navigation-compose = "1.2.0"
security-crypto = "1.1.0-alpha06"
credentials = "1.5.0-rc01"
lifecycle = "2.8.7"

[libraries]
# AndroidX & Compose
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version = "1.15.0" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version = "1.10.0" }

compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
compose-ui = { group = "androidx.compose.ui", name = "ui" }
compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
compose-material3 = { group = "androidx.compose.material3", name = "material3" }
compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }

# Identity & Security
androidx-credentials = { group = "androidx.credentials", name = "credentials", version.ref = "credentials" }
androidx-credentials-play-services = { group = "androidx.credentials", name = "credentials-play-services-auth", version.ref = "credentials" }
google-id = { group = "com.google.android.libraries.identity.googleid", name = "googleid", version = "1.1.1" }
androidx-security-crypto = { group = "androidx.security", name = "security-crypto", version.ref = "security-crypto" }

# Networking & JSON
retrofit-core = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-converter-moshi = { group = "com.squareup.retrofit2", name = "converter-moshi", version.ref = "retrofit" }
okhttp-logging = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
moshi-kotlin = { group = "com.squareup.moshi", name = "moshi-kotlin", version = "1.15.2" }
moshi-codegen = { group = "com.squareup.moshi", name = "moshi-kotlin-codegen", version = "1.15.2" }

# Storage & Background Sync
room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-work-runtime-ktx = { group = "androidx.work", name = "work-runtime-ktx", version.ref = "workmanager" }

# Dependency Injection
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-compiler", version.ref = "hilt" }
androidx-hilt-work = { group = "androidx.hilt", name = "hilt-work", version = "1.2.0" }
androidx-hilt-compiler = { group = "androidx.hilt", name = "hilt-compiler", version = "1.2.0" }
androidx-hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hilt-navigation-compose" }

# Coroutines
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
app/src/main/java/com/companion/sheets/
├── SheetsCompanionApp.kt
├── core/
│   ├── auth/
│   │   ├── AuthManager.kt                 // Credential Manager / GIS integration
│   │   ├── TokenStorage.kt                // EncryptedSharedPreferences wrapper
│   │   └── AuthInterceptor.kt             // Injects Bearer tokens & handles refresh
│   ├── network/
│   │   ├── GoogleWorkspaceClient.kt       // Retrofit & OkHttp provider
│   │   └── ExponentialBackoffInterceptor.kt // Rate-limiting & 429 backoff
│   └── util/
│       └── Result.kt                      // Sealed Result Monad
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt                 // Room DB instance
│   │   ├── dao/
│   │   │   ├── OfflineActionDao.kt        // Mutation queue DAO
│   │   │   └── ScriptSnippetDao.kt        // Local command strip templates
│   │   └── entity/
│   │       ├── OfflineActionEntity.kt
│   │       └── ScriptSnippetEntity.kt
│   ├── remote/
│   │   ├── api/
│   │   │   ├── GoogleSheetsApi.kt         // Sheets API v4 endpoints
│   │   │   ├── AppsScriptApi.kt          // Apps Script REST API v1
│   │   │   └── GoogleDriveApi.kt          // Drive API v3 (script discovery)
│   │   └── dto/                           // Request / Response Data Transfer Objects
│   └── repository/
│       ├── SheetsRepositoryImpl.kt
│       ├── ScriptManagementRepositoryImpl.kt
│       └── OfflineQueueRepositoryImpl.kt
├── domain/
│   ├── engine/
│   │   ├── ExecutionEngine.kt             // Strategy interface
│   │   ├── DirectSheetsEngine.kt          // Sheets API v4 strategy
│   │   └── MacroScriptEngine.kt           // Apps Script remote run strategy
│   ├── model/
│   │   ├── SpreadsheetRef.kt
│   │   ├── RangeAddress.kt
│   │   ├── CellMutation.kt
│   │   └── ScriptProject.kt
│   ├── recorder/
│   │   ├── ActionRecorder.kt              // State machine capturing actions
│   │   └── AppsScriptTranspiler.kt        // Transpiles mutations -> .gs code
│   └── repository/
│       ├── SheetsRepository.kt
│       └── ScriptManagementRepository.kt
├── worker/
│   └── OfflineSyncWorker.kt               // WorkManager sequential sync worker
└── ui/
    ├── theme/
    │   ├── Color.kt
    │   ├── Theme.kt
    │   └── Type.kt
    ├── components/
    │   ├── CommandStripBar.kt             // One-tap macro inject command strips
    │   ├── StatusBadge.kt
    │   └── ParameterSheet.kt              // Expandable macro parameter modal
    └── screens/
        ├── dashboard/                     // Spreadsheet picker & active sheet status
        ├── direct_actions/                // Batch format, named ranges, data validation
        ├── macro_runner/                  // Bound function execution & logs
        └── script_editor/                 // Script tree viewer, injector & recorder
ui/
├── components/
│   ├── CommandStripBar.kt          // One-tap macro command strips
│   ├── ActionRecorderDock.kt       // Floating recording & transpiler deploy dock
│   ├── BatchFormattingPalette.kt   // Direct format toolbar & cell styling controls
│   └── OfflineSyncBadge.kt         // Live Room + WorkManager pending sync status indicator
├── viewmodel/
│   └── WorkspaceViewModel.kt       // State container bridging engines, recorder, & queue
└── screens/
    └── WorkspaceScreen.kt          // Primary screen integrating all modules
