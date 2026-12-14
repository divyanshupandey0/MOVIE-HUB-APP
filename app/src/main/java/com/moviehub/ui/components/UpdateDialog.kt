package com.moviehub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.moviehub.data.update.ApkDownloadState
import com.moviehub.data.update.ApkInstaller
import com.moviehub.data.update.UpdateManifest

@Composable
fun UpdateDialog(
    manifest: UpdateManifest,
    currentVersion: String,
    isMandatory: Boolean,
    downloadState: ApkDownloadState,
    onUpdateNow: () -> Unit,
    onInstallReady: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(20.dp)

    Dialog(
        onDismissRequest = { if (!isMandatory) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory,
            dismissOnClickOutside = !isMandatory
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color(0xFF0B0B0F))
                .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isMandatory) "Mandatory Update Required" else "New Update Available",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Current: v$currentVersion  •  Latest: v${manifest.versionName}",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 13.sp
                )
                if (manifest.apkSize > 0) {
                    val mb = manifest.apkSize / (1024.0 * 1024.0)
                    Text(
                        text = String.format("Package size: %.1f MB", mb),
                        color = Color.White.copy(alpha = 0.56f),
                        fontSize = 12.sp
                    )
                }

                if (isMandatory) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "This update includes critical compatibility or security fixes and must be installed to continue.",
                        color = Color(0xFFFF6B6B),
                        fontSize = 12.sp
                    )
                }

                if (manifest.releaseNotes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        manifest.releaseNotes.forEach { note ->
                            Text(
                                text = "• $note",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                when (downloadState) {
                    is ApkDownloadState.Downloading -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { downloadState.progressPercent / 100f },
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFFE50914),
                            trackColor = Color.White.copy(alpha = 0.15f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val dlMb = downloadState.downloadedBytes / (1024.0 * 1024.0)
                        val totMb = downloadState.totalBytes / (1024.0 * 1024.0)
                        Text(
                            text = String.format("Downloading %d%% (%.1f / %.1f MB)", downloadState.progressPercent, dlMb, totMb),
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 12.sp
                        )
                    }
                    is ApkDownloadState.Verifying -> {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Verifying SHA-256 checksum & package...",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                    is ApkDownloadState.Error -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = downloadState.message,
                            color = Color(0xFFFF6B6B),
                            fontSize = 12.sp
                        )
                    }
                    is ApkDownloadState.ReadyToInstall -> {
                        if (!ApkInstaller.canRequestPackageInstalls(context)) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Allow \"Install unknown apps\" for Movie Hub in Settings, then tap Install.",
                                color = Color(0xFFFFD166),
                                fontSize = 12.sp
                            )
                        }
                    }
                    ApkDownloadState.Idle -> Unit
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isMandatory && downloadState !is ApkDownloadState.Downloading) {
                        TextButton(onClick = onDismiss) {
                            Text("Later", color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                    val isDownloading = downloadState is ApkDownloadState.Downloading || downloadState is ApkDownloadState.Verifying
                    Button(
                        enabled = !isDownloading,
                        onClick = {
                            if (downloadState is ApkDownloadState.ReadyToInstall) {
                                onInstallReady(downloadState.filePath)
                            } else {
                                onUpdateNow()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE50914),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = when (downloadState) {
                                is ApkDownloadState.ReadyToInstall -> "Install"
                                is ApkDownloadState.Error -> "Retry"
                                is ApkDownloadState.Downloading -> "Downloading..."
                                is ApkDownloadState.Verifying -> "Verifying..."
                                ApkDownloadState.Idle -> "Update Now"
                            }
                        )
                    }
                }
            }
        }
    }
}
