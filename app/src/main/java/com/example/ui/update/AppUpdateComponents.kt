package com.example.ui.update

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.AppApkInstaller
import com.example.model.AppReleaseInfo
import com.example.model.SchoolUserProfile
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashCyanBright
import com.example.ui.theme.UdbhashDangerBg
import com.example.ui.theme.UdbhashDangerBorder
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSoftSurface
import com.example.ui.theme.UdbhashSuccessBg
import com.example.ui.theme.UdbhashSuccessBorder
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.UdbhashWarningAmber
import com.example.ui.theme.UdbhashWarningBg
import com.example.ui.theme.UdbhashWarningBorder
import com.example.ui.theme.isBengali
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle
import com.example.ui.theme.udbhashIsDarkMode

@Composable
fun AppUpdatePromptDialog(
    uiState: AppUpdateUiState,
    onDownloadAndInstall: () -> Unit,
    onInstallReadyApk: () -> Unit,
    onResumeAfterInstallPermission: () -> Unit,
    onCancelDownload: () -> Unit,
    onDismissOptional: () -> Unit
) {
    val release = uiState.latestRelease ?: return
    if (!uiState.shouldShowUpdateDialog) return

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isMandatory = uiState.isMandatoryUpdate
    val notes = release.localizedNotes(isBengali())
    val sizeText = AppReleaseInfo.formatFileSize(release.fileSizeBytes)

    DisposableEffect(lifecycleOwner, uiState.showNeedsInstallPermissionPrompt) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && uiState.showNeedsInstallPermissionPrompt) {
                onResumeAfterInstallPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    AlertDialog(
        onDismissRequest = {
            if (!isMandatory && uiState.downloadState !is ApkDownloadState.Downloading) {
                onDismissOptional()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory && uiState.downloadState !is ApkDownloadState.Downloading,
            dismissOnClickOutside = !isMandatory && uiState.downloadState !is ApkDownloadState.Downloading
        ),
        containerColor = UdbhashPureWhite,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashRoyalBlue.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = if (udbhashIsDarkMode) UdbhashCyanBright else UdbhashRoyalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = if (isMandatory) {
                            tr("জরুরি অ্যাপ আপডেট", "Required App Update")
                        } else {
                            tr("নতুন আপডেট পাওয়া গেছে", "New Update Available")
                        },
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = "v${uiState.currentVersionName} (${uiState.currentVersionCode}) → v${release.latestVersionName} (${release.latestVersionCode})" +
                            if (sizeText.isNotEmpty()) " • $sizeText" else "",
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = UdbhashAccentInk
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (notes.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = UdbhashSoftSurface,
                        border = BorderStroke(1.dp, UdbhashCardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = tr("নতুন সংস্করণে যা থাকছে:", "What's new in this version:"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = UdbhashNavy
                            )
                            Text(
                                text = notes,
                                fontFamily = BengaliFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = UdbhashSlateText
                            )
                        }
                    }
                }

                if (release.sha256Checksum.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = UdbhashSuccessGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tr("SHA-256 নিরাপত্তা যাচাই সক্রিয়", "SHA-256 security verification enabled"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = UdbhashSuccessGreen
                        )
                    }
                }

                when (val dl = uiState.downloadState) {
                    is ApkDownloadState.Downloading -> {
                        val fraction = (dl.progressPercent / 100f).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = tr("APK ডাউনলোড হচ্ছে...", "Downloading APK..."),
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = UdbhashNavy
                                )
                                Text(
                                    text = "${dl.progressPercent}%",
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = UdbhashAccentInk
                                )
                            }
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = UdbhashRoyalBlue,
                                trackColor = UdbhashSoftSurface
                            )
                            val downloadedStr = AppReleaseInfo.formatFileSize(dl.downloadedBytes)
                            val totalStr = AppReleaseInfo.formatFileSize(dl.totalBytes)
                            if (downloadedStr.isNotEmpty()) {
                                Text(
                                    text = if (totalStr.isNotEmpty()) "$downloadedStr / $totalStr" else downloadedStr,
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 11.5.sp,
                                    color = UdbhashSlateText
                                )
                            }
                        }
                    }

                    is ApkDownloadState.ReadyToInstall -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (uiState.showNeedsInstallPermissionPrompt) UdbhashWarningBg else UdbhashSuccessBg,
                            border = BorderStroke(
                                1.dp,
                                if (uiState.showNeedsInstallPermissionPrompt) UdbhashWarningBorder else UdbhashSuccessBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (uiState.showNeedsInstallPermissionPrompt) {
                                        tr(
                                            "ইনস্টল শুরু করতে ফোনের সেটিংস থেকে 'Allow from this source' অনুমতি চালু করুন।",
                                            "Enable 'Allow from this source' in Android settings to install this update."
                                        )
                                    } else {
                                        tr(
                                            "APK ডাউনলোড ও যাচাই সম্পন্ন! নিচের 'ইনস্টল করুন' বাটনে ট্যাপ করুন।",
                                            "APK downloaded & verified! Tap 'Install Now' below to apply update."
                                        )
                                    },
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = if (uiState.showNeedsInstallPermissionPrompt) UdbhashWarningAmber else UdbhashSuccessGreen
                                )
                                if (uiState.showNeedsInstallPermissionPrompt) {
                                    OutlinedButton(
                                        onClick = {
                                            AppApkInstaller.buildUnknownSourcesSettingsIntent(context)?.let {
                                                context.startActivity(it)
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("app_update_permission_settings_btn"),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, UdbhashWarningBorder)
                                    ) {
                                        Text(
                                            text = tr("অনুমতি সেটিংস খুলুন", "Open Install Permission Settings"),
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = UdbhashWarningAmber
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is ApkDownloadState.Error -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = UdbhashDangerBg,
                            border = BorderStroke(1.dp, UdbhashDangerBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = UdbhashDangerRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = dl.message,
                                        fontFamily = BengaliFontFamily,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = UdbhashDangerRed
                                    )
                                }
                                TextButton(
                                    onClick = { AppApkInstaller.openDownloadUrlInBrowser(context, release.apkDownloadUrl) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = UdbhashAccentInk
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = tr("ব্রাউজারে APK ডাউনলোড করুন", "Download APK in Browser"),
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = UdbhashAccentInk
                                    )
                                }
                            }
                        }
                    }

                    ApkDownloadState.Idle -> Unit
                }
            }
        },
        confirmButton = {
            when (uiState.downloadState) {
                is ApkDownloadState.Downloading -> {
                    OutlinedButton(
                        onClick = onCancelDownload,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("app_update_cancel_download_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = tr("বাতিল করুন", "Cancel"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = UdbhashSlateText
                        )
                    }
                }

                is ApkDownloadState.ReadyToInstall -> {
                    Button(
                        onClick = onInstallReadyApk,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("app_update_install_now_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        )
                    ) {
                        Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tr("ইনস্টল করুন", "Install Now"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                else -> {
                    Button(
                        onClick = onDownloadAndInstall,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("app_update_download_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        )
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tr("এখনই আপডেট করুন", "Update Now"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        dismissButton = {
            if (!isMandatory && uiState.downloadState !is ApkDownloadState.Downloading) {
                TextButton(
                    onClick = onDismissOptional,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("app_update_later_btn")
                ) {
                    Text(
                        text = tr("পরে আপডেট করব", "Later"),
                        fontFamily = BengaliFontFamily,
                        color = UdbhashSlateText
                    )
                }
            }
        }
    )
}

@Composable
fun AppVersionAndUpdateCard(
    uiState: AppUpdateUiState,
    onCheckForUpdates: () -> Unit,
    onOpenUpdateDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasUpdate = uiState.isUpdateAvailable
    val release = uiState.latestRelease

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_app_update_card"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, if (hasUpdate) UdbhashRoyalBlue.copy(alpha = 0.45f) else UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = (if (hasUpdate) UdbhashRoyalBlue else UdbhashSuccessGreen).copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hasUpdate) Icons.Rounded.NewReleases else Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = if (hasUpdate) UdbhashAccentInk else UdbhashSuccessGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("অ্যাপ ভার্সন ও সরাসরি APK আপডেট", "App Version & Direct APK Updates"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "বর্তমান ভার্সন: v${uiState.currentVersionName} (Build ${uiState.currentVersionCode})",
                            "Installed Version: v${uiState.currentVersionName} (Build ${uiState.currentVersionCode})"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashSlateText
                    )
                }
            }

            if (hasUpdate && release != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashRoyalBlue.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    "নতুন আপডেট: v${release.latestVersionName} (Build ${release.latestVersionCode})",
                                    "New Version: v${release.latestVersionName} (Build ${release.latestVersionCode})"
                                ),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = UdbhashAccentInk
                            )
                            val sizeText = AppReleaseInfo.formatFileSize(release.fileSizeBytes)
                            if (sizeText.isNotEmpty()) {
                                Text(
                                    text = tr("ফাইল সাইজ: $sizeText", "Size: $sizeText"),
                                    fontFamily = BengaliFontFamily,
                                    fontSize = 12.sp,
                                    color = UdbhashSlateText
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onOpenUpdateDialog,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_open_update_dialog_btn"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = UdbhashRoyalBlue,
                                contentColor = UdbhashOnPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tr("আপডেট করুন", "Update"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            uiState.checkFeedbackMessage?.let { feedback ->
                Text(
                    text = feedback,
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    color = if (hasUpdate) UdbhashAccentInk else UdbhashSlateText
                )
            }

            OutlinedButton(
                onClick = onCheckForUpdates,
                enabled = !uiState.isChecking,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("settings_check_updates_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, UdbhashCardBorder)
            ) {
                if (uiState.isChecking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = UdbhashAccentInk,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = tr("নতুন আপডেট যাচাই করুন", "Check for Updates"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = UdbhashNavy
                )
            }
        }
    }
}

@Composable
fun AdminAppReleaseManagerCard(
    uiState: AppUpdateUiState,
    actorProfile: SchoolUserProfile,
    viewModel: AppUpdateViewModel,
    modifier: Modifier = Modifier
) {
    val form = uiState.adminForm
    val apkChecksumPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.inspectLocalApkForChecksum(uri)
        }
    }
    val apkPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.uploadSelectedApkFile(uri, actorProfile.schoolCode)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_app_release_card"),
        shape = RoundedCornerShape(16.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = UdbhashRoyalBlue.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = UdbhashAccentInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("অ্যাডমিন APK রিলিজ পাবলিশার", "Admin Direct APK Release Publisher"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "নতুন APK আপলোড বা লিংক যুক্ত করে প্রকাশ করলে সকল ফোনে আপডেট নোটিশ যাবে",
                            "Upload a new signed APK or link to notify all connected devices immediately"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = UdbhashSlateText
                    )
                }
            }

            uiState.latestRelease?.let { live ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = UdbhashSoftSurface,
                    border = BorderStroke(1.dp, UdbhashCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(16.dp))
                        Text(
                            text = tr(
                                "সর্বশেষ প্রকাশিত: v${live.latestVersionName} (Build ${live.latestVersionCode})",
                                "Live Published: v${live.latestVersionName} (Build ${live.latestVersionCode})"
                            ),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = UdbhashNavy
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = form.versionCodeInput,
                    onValueChange = viewModel::onAdminVersionCodeChange,
                    label = {
                        Text(
                            tr("Version Code", "Version Code"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp
                        )
                    },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_release_version_code_input")
                )
                OutlinedTextField(
                    value = form.versionNameInput,
                    onValueChange = viewModel::onAdminVersionNameChange,
                    label = {
                        Text(
                            tr("Version Name", "Version Name"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp
                        )
                    },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_release_version_name_input")
                )
            }

            OutlinedButton(
                onClick = {
                    apkChecksumPickerLauncher.launch(
                        arrayOf("application/vnd.android.package-archive", "application/octet-stream")
                    )
                },
                enabled = !form.isUploadingApk && !form.isPublishing,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_release_inspect_apk_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, UdbhashRoyalBlue.copy(alpha = 0.55f))
            ) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = tr("ফোন থেকে APK বেছে SHA-256 ও সাইজ নিন (ফ্রি)", "Pick Local .apk for SHA-256 & Size (Free)"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = UdbhashNavy
                )
            }

            TextButton(
                onClick = {
                    apkPickerLauncher.launch(
                        arrayOf("application/vnd.android.package-archive", "application/octet-stream")
                    )
                },
                enabled = !form.isUploadingApk && !form.isPublishing,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_release_upload_apk_btn")
            ) {
                if (form.isUploadingApk) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = UdbhashAccentInk,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = tr("প্রসেস হচ্ছে (${form.uploadProgressPercent}%)...", "Processing (${form.uploadProgressPercent}%)..."),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = UdbhashAccentInk
                    )
                } else {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = UdbhashAccentInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tr(
                            "অথবা Firebase Storage-এ সরাসরি আপলোড (Blaze প্ল্যান)",
                            "Or Upload Directly to Firebase Storage (Requires Blaze)"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = UdbhashAccentInk
                    )
                }
            }

            OutlinedTextField(
                value = form.apkDownloadUrlInput,
                onValueChange = viewModel::onAdminUrlChange,
                label = {
                    Text(
                        tr("APK ডাউনলোড লিংক (HTTPS)", "APK Download URL (HTTPS)"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp
                    )
                },
                placeholder = {
                    Text(
                        "https://github.com/.../app-debug.apk",
                        fontSize = 12.5.sp
                    )
                },
                singleLine = true,
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_release_url_input")
            )

            OutlinedTextField(
                value = form.sha256Input,
                onValueChange = viewModel::onAdminSha256Change,
                label = {
                    Text(
                        tr("SHA-256 চেকসাম (ঐচ্ছিক, নিরাপত্তার জন্য)", "SHA-256 Checksum (Optional, Recommended)"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp
                    )
                },
                singleLine = true,
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_release_sha256_input")
            )

            OutlinedTextField(
                value = form.releaseNotesBnInput,
                onValueChange = viewModel::onAdminNotesBnChange,
                label = {
                    Text(
                        tr("আপডেট নোটস (বাংলা)", "Release Notes (Bengali)"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp
                    )
                },
                minLines = 2,
                maxLines = 4,
                textStyle = udbhashInputTextStyle(),
                colors = udbhashInputColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_release_notes_bn_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("বাধ্যতামূলক আপডেট (Force Update)", "Mandatory Update (Force Update)"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = UdbhashNavy
                    )
                    Text(
                        text = tr(
                            "চালু থাকলে পুরোনো ভার্সনে অ্যাপ ব্যবহার করতে গেলে আপডেট আবশ্যক হবে",
                            "Users on older versions must update before continuing"
                        ),
                        fontFamily = BengaliFontFamily,
                        fontSize = 11.5.sp,
                        color = UdbhashSlateText
                    )
                }
                Switch(
                    checked = form.mandatoryUpdate,
                    onCheckedChange = viewModel::onAdminMandatoryChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = UdbhashRoyalBlue),
                    modifier = Modifier.testTag("admin_release_mandatory_switch")
                )
            }

            AnimatedVisibility(visible = form.errorMessage != null) {
                form.errorMessage?.let { err ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = UdbhashDangerBg,
                        border = BorderStroke(1.dp, UdbhashDangerBorder)
                    ) {
                        Text(
                            text = err,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            color = UdbhashDangerRed,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = form.statusMessage != null) {
                form.statusMessage?.let { ok ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = UdbhashSuccessBg,
                        border = BorderStroke(1.dp, UdbhashSuccessBorder)
                    ) {
                        Text(
                            text = ok,
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            color = UdbhashSuccessGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = UdbhashCardBorder)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = UdbhashSuccessGreen, modifier = Modifier.size(16.dp))
                Text(
                    text = tr(
                        "সতর্কতা: পুরোনো ফোনে আপডেট ইনস্টল হতে অবশ্যই একই Keystore দিয়ে সাইন করা এবং বড় Version Code-এর APK হতে হবে।",
                        "Important: APK must use the same signing keystore and a higher Version Code to update existing installs."
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = UdbhashSlateText
                )
            }

            Button(
                onClick = { viewModel.publishAdminRelease(actorProfile) },
                enabled = !form.isPublishing && !form.isUploadingApk,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("admin_release_publish_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashRoyalBlue,
                    contentColor = UdbhashOnPrimary
                )
            ) {
                if (form.isPublishing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = UdbhashOnPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = tr("নতুন আপডেট প্রকাশ করুন", "Publish Update to All Devices"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
