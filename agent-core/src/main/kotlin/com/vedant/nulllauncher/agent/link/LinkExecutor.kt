package com.vedant.nulllauncher.agent.link

import com.vedant.nulllauncher.core.model.PendingAction

/** Runs a validated action on the device. Implemented in :core:data. */
interface LinkExecutor {
    suspend fun open(action: PendingAction): ExecutionResult
}

sealed interface ExecutionResult {
    data class Opened(val target: String, val viaPackage: String?) : ExecutionResult
    data class Failed(val reason: String) : ExecutionResult
}

/** Looks up installed launcher apps by name, for "open <app>" fast paths. */
interface InstalledAppLookup {
    suspend fun findPackage(appName: String): AppMatch?
    suspend fun installedApps(): List<AppMatch>
}

data class AppMatch(val packageName: String, val label: String)
