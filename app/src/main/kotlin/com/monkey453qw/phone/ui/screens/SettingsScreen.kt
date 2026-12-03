package com.monkey453qw.phone.ui.screens

import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.monkey453qw.phone.core.DeviceReport
import com.monkey453qw.phone.core.LogBuffer
import com.monkey453qw.phone.core.PermissionChecks
import com.monkey453qw.phone.core.SettingsStore
import com.monkey453qw.phone.core.SimAccounts
import com.monkey453qw.phone.core.ThemeMode
import com.monkey453qw.phone.ui.components.DividerLine
import com.monkey453qw.phone.ui.components.SectionLabel
import com.monkey453qw.phone.ui.components.StatusPill
import com.monkey453qw.phone.ui.components.StatusTone
import com.monkey453qw.phone.ui.components.TactileButton
import com.monkey453qw.phone.ui.components.TactileCard
import com.monkey453qw.phone.ui.components.TactileSegmented
import com.monkey453qw.phone.ui.components.TactileSwitch
import com.monkey453qw.phone.ui.theme.PhoneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SOURCE_URL = "https://github.com/Monkey453qw/phone"

@Composable
fun SettingsScreen(
    settings: SettingsStore,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val packageName = context.packageName
    var refresh by remember { mutableIntStateOf(0) }
    var showLicenses by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf<String?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    LaunchedEffectLog()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        LogBuffer.log("permissions", "result granted=$granted")
        refresh++
    }

    val contactsGranted = remember(refresh) { PermissionChecks.isGranted(context, PermissionChecks.CONTACTS) }
    val phoneStateGranted = remember(refresh) { PermissionChecks.isGranted(context, PermissionChecks.PHONE_STATE) }
    val callGranted = remember(refresh) { PermissionChecks.isGranted(context, PermissionChecks.CALL_PHONE) }
    val sims = remember(refresh) { SimAccounts.load(context) }
    val batteryIgnored = remember(refresh) { batteryIgnored(context) }
    val notificationsEnabled = remember(refresh) { notificationsEnabled(context) }
    val fullScreenAllowed = remember(refresh) { fullScreenIntentAllowed(context) }

    val versionName = remember {
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrNull() ?: "0.1.0"
    }

    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TactileButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.ChevronLeft,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "offline preview build",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        section("Appearance") {
            TactileCard {
                SettingRow(
                    icon = Icons.Outlined.DarkMode,
                    title = "Theme",
                    subtitle = "System follows Android's light and dark setting",
                )
                Spacer(Modifier.height(10.dp))
                TactileSegmented(
                    options = ThemeMode.entries,
                    selected = settings.themeMode,
                    onSelect = { settings.themeMode = it },
                    label = {
                        when (it) {
                            ThemeMode.SYSTEM -> "System"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        section("Keypad") {
            TactileCard {
                SettingRow(
                    icon = Icons.Outlined.VolumeUp,
                    title = "Dialpad tones",
                    subtitle = "Plays a DTMF tone for each key",
                    trailing = {
                        TactileSwitch(
                            checked = settings.tonesEnabled,
                            onCheckedChange = { settings.tonesEnabled = it },
                        )
                    },
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                SettingRow(
                    icon = Icons.Outlined.Vibration,
                    title = "Haptic feedback",
                    subtitle = "Short tick when a key is pressed",
                    trailing = {
                        TactileSwitch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = { settings.hapticsEnabled = it },
                        )
                    },
                )
            }
        }

        section("Permissions") {
            TactileCard {
                PermissionRow(
                    icon = Icons.Outlined.Contacts,
                    title = "Contacts",
                    subtitle = if (contactsGranted) "T9 name search is active" else "Needed for T9 name search",
                    granted = contactsGranted,
                    onGrant = { permissionLauncher.launch(PermissionChecks.CONTACTS) },
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                PermissionRow(
                    icon = Icons.Outlined.SimCard,
                    title = "Phone state",
                    subtitle = if (phoneStateGranted) "SIM labels are readable" else "Reads dual-SIM labels",
                    granted = phoneStateGranted,
                    onGrant = { permissionLauncher.launch(PermissionChecks.PHONE_STATE) },
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                PermissionRow(
                    icon = Icons.Outlined.Phone,
                    title = "Place calls",
                    subtitle = if (callGranted) {
                        "Calls start directly in the system call UI"
                    } else {
                        "Without it, the system dialer opens with the number filled"
                    },
                    granted = callGranted,
                    onGrant = { permissionLauncher.launch(PermissionChecks.CALL_PHONE) },
                )
                Spacer(Modifier.height(12.dp))
                FullWidthPill(
                    label = "Open app settings",
                    icon = Icons.Outlined.OpenInNew,
                    onClick = { openExternal(context, appDetailsIntent(context)) },
                )
            }
        }

        section("Device") {
            TactileCard {
                SettingRow(
                    icon = Icons.Outlined.Phone,
                    title = "${Build.MANUFACTURER} ${Build.MODEL}",
                    subtitle = "Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}",
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                SettingRow(
                    icon = Icons.Outlined.SimCard,
                    title = "SIM accounts",
                    subtitle = when {
                        sims.isEmpty() -> "No call-capable SIM reported"
                        else -> sims.joinToString(" · ") { it.label }
                    },
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                SettingRow(
                    icon = Icons.Outlined.Phone,
                    title = "Default Phone",
                    subtitle = "Not requested in this build. The role arrives with the in-call screen, so calls are never left ringing.",
                    trailing = { StatusPill("Not yet", StatusTone.WARNING) },
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                SettingRow(
                    icon = Icons.Outlined.WifiOff,
                    title = "Network",
                    subtitle = "No INTERNET permission. Contacts, call log and settings stay on this device.",
                    trailing = { StatusPill("Offline", StatusTone.SUCCESS) },
                )
            }
        }

        section("Readiness for in-call") {
            TactileCard {
                ReadinessRow(
                    icon = Icons.Outlined.BatteryAlert,
                    title = "Battery optimisation",
                    subtitle = if (batteryIgnored) {
                        "Exempt — the dialer can stay reachable"
                    } else {
                        "Exempt this app so incoming calls are not delayed"
                    },
                    ok = batteryIgnored,
                    action = "Open",
                    onAction = {
                        openExternal(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                    },
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                ReadinessRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Notifications",
                    subtitle = "Needed for the ongoing-call and missed-call notices",
                    ok = notificationsEnabled == true,
                    action = "Open",
                    onAction = { openExternal(context, notificationSettingsIntent(context)) },
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                ReadinessRow(
                    icon = Icons.Outlined.Fullscreen,
                    title = "Full-screen incoming call",
                    subtitle = when {
                        fullScreenAllowed == null -> "Android 13 does not expose this switch"
                        fullScreenAllowed -> "Allowed on the lock screen"
                        else -> "Blocked — calls would only show after unlock"
                    },
                    ok = fullScreenAllowed == true,
                    action = if (fullScreenAllowed == null) null else "Open",
                    onAction = if (fullScreenAllowed == null) {
                        null
                    } else {
                        { openExternal(context, fullScreenIntentSettingsIntent(context)) }
                    },
                )
            }
        }

        section("Diagnostics") {
            TactileCard {
                Text(
                    text = "Exports device, permission and telecom state to a text file in Downloads. Nothing is uploaded.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                FullWidthPill(
                    label = "Export report to Downloads",
                    icon = Icons.Outlined.Download,
                    onClick = {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    DeviceReport.export(context, DeviceReport.build(context))
                                }
                            }
                            exportMessage = result.fold(
                                onSuccess = { "Saved $it to Downloads" },
                                onFailure = { "Export failed: ${it.message}" },
                            )
                            Toast.makeText(context, exportMessage, Toast.LENGTH_LONG).show()
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                FullWidthPill(
                    label = "Copy report",
                    icon = Icons.Outlined.ContentCopy,
                    onClick = {
                        val report = DeviceReport.build(context)
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        val copied = runCatching {
                            clipboard?.setPrimaryClip(ClipData.newPlainText("phone diagnostics", report))
                        }.isSuccess
                        val message = if (copied) "Diagnostics copied" else "Could not copy diagnostics"
                        exportMessage = message
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    },
                )
                exportMessage?.let { message ->
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        section("About") {
            TactileCard {
                SettingRow(
                    icon = Icons.Outlined.Info,
                    title = "phone $versionName",
                    subtitle = "$packageName · preview build · Apache-2.0",
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                SettingRow(
                    icon = Icons.Outlined.OpenInNew,
                    title = "Source code",
                    subtitle = "github.com/Monkey453qw/phone",
                    trailing = {
                        ActionPill("Open") {
                            openExternal(context, Intent(Intent.ACTION_VIEW, Uri.parse(SOURCE_URL)))
                        }
                    },
                )
                DividerLine(Modifier.padding(vertical = 6.dp))
                SettingRow(
                    icon = Icons.Outlined.Description,
                    title = "Licenses",
                    subtitle = "Apache-2.0 plus the bundled OFL fonts",
                )
                Spacer(Modifier.height(10.dp))
                FullWidthPill(
                    label = "Read licenses",
                    icon = Icons.Outlined.Description,
                    onClick = { showLicenses = true },
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Calls, contacts and diagnostics never leave the device. There is no analytics and no network permission.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showLicenses) {
        LicensesDialog(onDismiss = { showLicenses = false })
    }
}

@Composable
private fun LaunchedEffectLog() {
    LaunchedEffect(Unit) { LogBuffer.log("ui", "settings") }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onGrant: () -> Unit,
) {
    SettingRow(
        icon = icon,
        title = title,
        subtitle = subtitle,
        trailing = {
            if (granted) {
                StatusPill("Granted", StatusTone.SUCCESS, icon = Icons.Outlined.Check)
            } else {
                ActionPill("Allow", onGrant)
            }
        },
    )
}

@Composable
private fun ReadinessRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ok: Boolean,
    action: String?,
    onAction: (() -> Unit)?,
) {
    SettingRow(
        icon = icon,
        title = title,
        subtitle = subtitle,
        trailing = {
            if (ok) {
                StatusPill("Ready", StatusTone.SUCCESS, icon = Icons.Outlined.Check)
            } else if (action != null && onAction != null) {
                ActionPill(action, onAction)
            } else {
                StatusPill("Check", StatusTone.WARNING)
            }
        },
    )
}

@Composable
private fun ActionPill(label: String, onClick: () -> Unit) {
    TactileButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = label },
        shape = CircleShape,
        cornerRadius = 999.dp,
        elevation = 3.dp,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun FullWidthPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    TactileButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = CircleShape,
        cornerRadius = 999.dp,
        elevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun LicensesDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val licenses = remember {
        listOf(
            "Apache License 2.0" to "apache-2.0.txt",
            "Alata (OFL)" to "alata-OFL.txt",
            "Instrument Sans (OFL)" to "instrumentsans-OFL.txt",
            "Red Hat Mono (OFL)" to "redhatmono-OFL.txt",
        ).joinToString("\n\n${"-".repeat(64)}\n\n") { (title, file) ->
            "## $title\n\n" + runCatching {
                context.assets.open("licenses/$file").bufferedReader().use { it.readText() }
            }.getOrDefault("(missing: $file)")
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        title = { Text("Licenses") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = licenses,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun SectionLabelWithSpacing(title: String) {
    SectionLabel(title)
}

private fun LazyListScope.section(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    item {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionLabelWithSpacing(title)
            content()
        }
    }
}

private fun batteryIgnored(context: Context): Boolean = runCatching {
    context.getSystemService(PowerManager::class.java)
        ?.isIgnoringBatteryOptimizations(context.packageName)
}.getOrNull() ?: false

private fun notificationsEnabled(context: Context): Boolean? = runCatching {
    context.getSystemService(NotificationManager::class.java)?.areNotificationsEnabled()
}.getOrNull()

private fun fullScreenIntentAllowed(context: Context): Boolean? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return null
    return runCatching {
        context.getSystemService(NotificationManager::class.java)?.canUseFullScreenIntent()
    }.getOrNull() ?: false
}

private fun appDetailsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))

private fun notificationSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

private fun fullScreenIntentSettingsIntent(context: Context): Intent =
    Intent(
        Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
        Uri.parse("package:${context.packageName}"),
    )

private fun openExternal(context: Context, intent: Intent) {
    val launched = runCatching {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
    if (launched.isFailure) {
        Toast.makeText(context, "No app can open that screen", Toast.LENGTH_SHORT).show()
    }
}
