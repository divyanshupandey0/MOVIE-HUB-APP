package com.moviehub.ui.settings.pages

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Text
import com.moviehub.data.update.AppUpdateManager
import com.moviehub.data.update.UpdateCheckResult
import com.moviehub.ui.components.UpdateDialog
import com.moviehub.ui.settings.components.OpenSettingsRow
import com.moviehub.ui.settings.components.OpenSettingsSectionHeader
import com.moviehub.ui.settings.components.SettingsScaffold
import com.moviehub.ui.theme.AppTypography
import com.moviehub.ui.theme.Dimens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppUpdatesSettingsPage(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val appUpdateManager = remember(context) { AppUpdateManager.getInstance(context) }
    val updateState by appUpdateManager.updateState.collectAsState()
    val downloadState by appUpdateManager.downloadState.collectAsState()
    val (installedVerName, installedVerCode) = remember(context) { appUpdateManager.getInstalledVersionInfo() }
    var showUpdateDialog by remember { mutableStateOf(false) }

    val statusText = when (val s = updateState) {
        is UpdateCheckResult.Idle -> "Tap Check for Updates to verify"
        is UpdateCheckResult.Checking -> "Checking GitHub for updates..."
        is UpdateCheckResult.UpToDate -> "You're using the latest version."
        is UpdateCheckResult.UpdateAvailable -> "New version available: v${s.manifest.versionName}"
        is UpdateCheckResult.Error -> s.message
        else -> ""
    }
    val latestVerText = when (val s = updateState) {
        is UpdateCheckResult.UpdateAvailable -> "v${s.manifest.versionName} (Code ${s.manifest.versionCode})"
        is UpdateCheckResult.UpToDate -> "v${s.currentVersion} (Code ${s.currentCode})"
        else -> "—"
    }
    val lastCheckedMs = when (val s = updateState) {
        is UpdateCheckResult.UpToDate -> s.checkedAtMs
        is UpdateCheckResult.UpdateAvailable -> s.checkedAtMs
        is UpdateCheckResult.Error -> s.checkedAtMs
        else -> 0L
    }
    val lastCheckedText = remember(lastCheckedMs) {
        if (lastCheckedMs <= 0L) "Never"
        else SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(lastCheckedMs))
    }

    SettingsScaffold(
        title = "Application Update",
        onBack = onBack
    ) { _ ->
        OpenSettingsSectionHeader(title = "Version & Status")

        OpenSettingsRow(
            title = "Current Version: v$installedVerName (Code $installedVerCode)",
            subtitle = "Latest: $latestVerText • Last checked: $lastCheckedText\n$statusText",
            onClick = { appUpdateManager.checkForUpdates(forceManual = true) },
            trailingContent = {
                Text(
                    text = if (updateState is UpdateCheckResult.Checking) "Checking..." else "Check for Updates",
                    color = Color(0xFFE50914),
                    style = AppTypography.labelMedium
                )
            }
        )

        val available = updateState as? UpdateCheckResult.UpdateAvailable
        if (available != null) {
            OpenSettingsRow(
                title = "Update Now (v${available.manifest.versionName})",
                subtitle = if (available.isMandatory) "Mandatory update required" else "Tap to download and install",
                onClick = { showUpdateDialog = true },
                trailingContent = {
                    Text(
                        text = "Update Now",
                        color = Color(0xFFE50914),
                        style = AppTypography.labelMedium
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(Dimens.spacing24))
    }

    val available = updateState as? UpdateCheckResult.UpdateAvailable
    if (showUpdateDialog && available != null) {
        UpdateDialog(
            manifest = available.manifest,
            currentVersion = available.currentVersion,
            isMandatory = available.isMandatory,
            downloadState = downloadState,
            onUpdateNow = { appUpdateManager.startDownloadAndInstall(available.manifest) },
            onInstallReady = { path -> appUpdateManager.triggerInstall(path) },
            onDismiss = { showUpdateDialog = false }
        )
    }
}
