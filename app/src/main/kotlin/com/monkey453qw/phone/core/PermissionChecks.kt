package com.monkey453qw.phone.core

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object PermissionChecks {
    const val CONTACTS: String = Manifest.permission.READ_CONTACTS
    const val PHONE_STATE: String = Manifest.permission.READ_PHONE_STATE
    const val CALL_PHONE: String = Manifest.permission.CALL_PHONE

    fun isGranted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
