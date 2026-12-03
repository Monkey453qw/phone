package com.monkey453qw.phone.core

import android.Manifest
import android.app.NotificationManager
import android.app.role.RoleManager
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.provider.MediaStore
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DeviceReport {
    private val stampFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val fileFormat = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")

    fun build(context: Context): String = buildString {
        val packageName = context.packageName
        val packageInfo = runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(packageName, 0)
        }.getOrNull()

        appendLine("phone diagnostics")
        appendLine("generated: ${LocalDateTime.now().format(stampFormat)}")
        appendLine()
        appendLine("[app]")
        appendLine("package: $packageName")
        appendLine("version: ${packageInfo?.versionName ?: "unknown"} (${packageInfo?.longVersionCode ?: 0L})")
        appendLine("no INTERNET permission: ${!internetDeclared(context)}")
        appendLine()
        appendLine("[device]")
        appendLine("manufacturer: ${Build.MANUFACTURER}")
        appendLine("model: ${Build.MODEL}")
        appendLine("device: ${Build.DEVICE}")
        appendLine("android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        appendLine("security patch: ${Build.VERSION.SECURITY_PATCH}")
        appendLine("abis: ${Build.SUPPORTED_ABIS.joinToString()}")
        appendMetrics(context)
        appendLine()
        appendLine("[permissions]")
        appendPermission(context, "contacts", PermissionChecks.CONTACTS)
        appendPermission(context, "phone state", PermissionChecks.PHONE_STATE)
        appendPermission(context, "call phone", PermissionChecks.CALL_PHONE)
        appendLine()
        appendLine("[telecom]")
        appendLine("default dialer role held: ${defaultDialerHeld(context) ?: "unknown"}")
        val sims = SimAccounts.load(context)
        appendLine("call-capable accounts: ${sims.size}")
        sims.forEachIndexed { index, sim -> appendLine("  ${index + 1}. ${sim.label}") }
        appendLine()
        appendLine("[readiness]")
        appendLine("battery optimisation ignored: ${batteryOptimisationIgnored(context) ?: "unknown"}")
        appendLine("notifications enabled: ${notificationsEnabled(context) ?: "unknown"}")
        appendLine("full-screen intent allowed: ${fullScreenIntentAllowed(context) ?: "unknown"}")
        appendLine("locale: ${Locale.getDefault().toLanguageTag()}")
        appendLine()
        appendLine("[log]")
        appendLine(LogBuffer.dump().ifBlank { "(empty)" })
    }

    fun export(context: Context, report: String): String {
        val name = "phone-diagnostics-${LocalDateTime.now().format(fileFormat)}.txt"
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create the report in Downloads")
        try {
            resolver.openOutputStream(uri)?.use { it.write(report.toByteArray(Charsets.UTF_8)) }
                ?: error("Could not open the report for writing")
        } catch (error: Throwable) {
            runCatching { resolver.delete(uri, null, null) }
            throw error
        }
        values.clear()
        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        LogBuffer.log("diagnostics", "exported $name")
        return name
    }

    private fun StringBuilder.appendMetrics(context: Context) {
        val metrics = context.resources.displayMetrics
        appendLine("display: ${metrics.widthPixels}x${metrics.heightPixels} @ ${metrics.densityDpi}dpi")
    }

    private fun StringBuilder.appendPermission(context: Context, label: String, permission: String) {
        val granted = PermissionChecks.isGranted(context, permission)
        appendLine("$label ($permission): ${if (granted) "granted" else "not granted"}")
    }

    private fun internetDeclared(context: Context): Boolean = runCatching {
        context.packageManager.checkPermission(Manifest.permission.INTERNET, context.packageName) ==
            PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    private fun defaultDialerHeld(context: Context): Boolean? = runCatching {
        context.getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_DIALER)
    }.getOrNull()

    private fun batteryOptimisationIgnored(context: Context): Boolean? = runCatching {
        context.getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(context.packageName)
    }.getOrNull()

    private fun notificationsEnabled(context: Context): Boolean? = runCatching {
        context.getSystemService(NotificationManager::class.java)?.areNotificationsEnabled()
    }.getOrNull()

    private fun fullScreenIntentAllowed(context: Context): Boolean? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return null
        return runCatching {
            context.getSystemService(NotificationManager::class.java)?.canUseFullScreenIntent()
        }.getOrNull()
    }
}
