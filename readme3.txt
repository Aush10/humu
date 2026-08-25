data/
├── remote/api/GoogleDriveApi.kt            // Discovers bound container scripts
└── repository/ScriptManagementRepositoryImpl.kt
domain/
├── model/ScriptModels.kt                   // ScriptFile, ProjectTree, MergeConflict
├── script/
│   ├── ScriptTreeMerger.kt                 // Non-destructive function-level merge engine
│   └── BoundScriptDiscoverer.kt            // Drive API v3 container bound project finder
└── repository/ScriptManagementRepository.kt // Repository contract