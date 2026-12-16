package com.vedant.nullapp.core.data.link

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.vedant.nullapp.agent.link.AppMatch
import com.vedant.nullapp.agent.link.DeepLinkCatalog
import com.vedant.nullapp.agent.link.ExecutionResult
import com.vedant.nullapp.agent.link.InstalledAppLookup
import com.vedant.nullapp.agent.link.LinkExecutor
import com.vedant.nullapp.core.model.ActionKind
import com.vedant.nullapp.core.model.PendingAction
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * The only place the shell touches the Android intent system. Everything that
 * arrives here has already been through the router and the link policy.
 */
@Singleton
class AndroidLinkExecutor @Inject constructor(
    @ApplicationContext private val context: Context,
) : LinkExecutor, InstalledAppLookup {

    override suspend fun open(action: PendingAction): ExecutionResult = withContext(Dispatchers.IO) {
        when (action.kind) {
            ActionKind.OPEN_APP -> launchPackage(action.target)
            ActionKind.DEEP_LINK -> launchUri(action.target)
            ActionKind.WEB_SEARCH -> launchUri(
                "https://www.google.com/search?q=" + URLEncoder.encode(action.target, "UTF-8"),
            )

            // Updates go through the updater module, which verifies the download first.
            ActionKind.INSTALL_UPDATE -> ExecutionResult.Failed("Updates are handled by the updater")
        }
    }

    override suspend fun findPackage(appName: String): AppMatch? = withContext(Dispatchers.IO) {
        val wanted = appName.trim().lowercase()
        if (wanted.isEmpty()) return@withContext null
        val apps = launcherApps()
        apps.firstOrNull { it.label.lowercase() == wanted }
            ?: apps.firstOrNull { it.label.lowercase().startsWith(wanted) }
            ?: apps.firstOrNull { it.packageName.lowercase().substringAfterLast('.') == wanted }
    }

    override suspend fun installedApps(): List<AppMatch> = withContext(Dispatchers.IO) { launcherApps() }

    private fun launcherApps(): List<AppMatch> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = context.packageManager.queryIntentActivities(intent, 0)
        return resolved
            .asSequence()
            .map { info ->
                AppMatch(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(context.packageManager).toString(),
                )
            }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun launchPackage(packageName: String): ExecutionResult {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?: return ExecutionResult.Failed("$packageName is not installed")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            ExecutionResult.Opened(packageName, packageName)
        }.getOrElse { error ->
            ExecutionResult.Failed(error.message ?: "Could not launch $packageName")
        }
    }

    private fun launchUri(uri: String): ExecutionResult {
        val parsed = Uri.parse(uri)
        val route = DeepLinkCatalog.route(uri)
        if (route != null) {
            for (packageName in route.packages) {
                val intent = Intent(Intent.ACTION_VIEW, parsed)
                    .setPackage(packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val resolvable = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
                if (resolvable != null) {
                    return runCatching {
                        context.startActivity(intent)
                        ExecutionResult.Opened(uri, packageName)
                    }.getOrElse { error ->
                        ExecutionResult.Failed(error.message ?: "Could not open $uri")
                    }
                }
            }
        }
        val browserIntent = Intent(Intent.ACTION_VIEW, parsed).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(browserIntent)
            ExecutionResult.Opened(uri, null)
        }.getOrElse {
            ExecutionResult.Failed("No app on this device can open that link")
        }
    }
}
