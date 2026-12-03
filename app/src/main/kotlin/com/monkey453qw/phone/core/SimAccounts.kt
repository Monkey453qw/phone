package com.monkey453qw.phone.core

import android.annotation.SuppressLint
import android.content.Context
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager

data class SimAccount(val label: String, val handle: PhoneAccountHandle)

object SimAccounts {
    @SuppressLint("MissingPermission")
    fun load(context: Context): List<SimAccount> {
        val telecom = context.getSystemService(TelecomManager::class.java) ?: return emptyList()
        return runCatching {
            telecom.callCapablePhoneAccounts.mapIndexedNotNull { index, handle ->
                val resolved = runCatching { telecom.getPhoneAccount(handle)?.label?.toString() }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() }
                SimAccount(label = resolved ?: "SIM ${index + 1}", handle = handle)
            }
        }.getOrElse { error ->
            LogBuffer.log("telecom", "could not read phone accounts: ${error.message}")
            emptyList()
        }
    }
}
