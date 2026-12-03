package com.monkey453qw.phone.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.PhoneNumberUtils

object CallLauncher {
    sealed interface Result {
        data object Dialing : Result
        data object DialerOpened : Result
        data object EmergencyHandoff : Result
        data class Failed(val reason: String) : Result
    }

    fun launch(context: Context, raw: String): Result {
        val number = PhoneNumber.sanitizeForUri(raw)
        if (PhoneNumber.digitsOf(number).isEmpty()) {
            return Result.Failed("Enter a number first")
        }
        if (isEmergency(number)) {
            return runCatching {
                open(context, Intent.ACTION_DIAL, number)
                LogBuffer.log("call", "emergency number handed to the system dialer")
                Result.EmergencyHandoff
            }.getOrElse {
                Result.Failed("The system emergency dialer did not open")
            }
        }

        val canCall = PermissionChecks.isGranted(context, PermissionChecks.CALL_PHONE)
        val action = if (canCall) Intent.ACTION_CALL else Intent.ACTION_DIAL
        return runCatching {
            open(context, action, number)
            LogBuffer.log("call", "action=$action digits=${PhoneNumber.digitsOf(number).length}")
            if (canCall) Result.Dialing else Result.DialerOpened
        }.getOrElse { error ->
            LogBuffer.log("call", "failed: ${error.message}")
            Result.Failed(error.message ?: "No dialer available")
        }
    }

    private fun isEmergency(raw: String): Boolean = runCatching {
        PhoneNumberUtils.isEmergencyNumber(PhoneNumber.digitsOf(raw))
    }.getOrDefault(false)

    private fun open(context: Context, action: String, number: String) {
        val intent = Intent(action, Uri.fromParts("tel", number, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}
