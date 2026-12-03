package com.monkey453qw.phone.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.telephony.TelephonyManager
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monkey453qw.phone.core.CallLauncher
import com.monkey453qw.phone.core.ContactEntry
import com.monkey453qw.phone.core.ContactsDirectory
import com.monkey453qw.phone.core.LogBuffer
import com.monkey453qw.phone.core.PermissionChecks
import com.monkey453qw.phone.core.PhoneNumber
import com.monkey453qw.phone.core.SettingsStore
import com.monkey453qw.phone.core.SimAccounts
import com.monkey453qw.phone.core.TonePlayer
import com.monkey453qw.phone.ui.components.StatusPill
import com.monkey453qw.phone.ui.components.StatusTone
import com.monkey453qw.phone.ui.components.TactileButton
import com.monkey453qw.phone.ui.components.TactileSegmented
import com.monkey453qw.phone.ui.theme.PhoneTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class KeypadKey(val digit: String, val letters: String)

private val KEYS = listOf(
    KeypadKey("1", "VM"),
    KeypadKey("2", "ABC"),
    KeypadKey("3", "DEF"),
    KeypadKey("4", "GHI"),
    KeypadKey("5", "JKL"),
    KeypadKey("6", "MNO"),
    KeypadKey("7", "PQRS"),
    KeypadKey("8", "TUV"),
    KeypadKey("9", "WXYZ"),
    KeypadKey("*", ""),
    KeypadKey("0", "+"),
    KeypadKey("#", ""),
)

@Composable
fun KeypadScreen(
    settings: SettingsStore,
    directory: ContactsDirectory,
) {
    val context = LocalContext.current
    val view = LocalView.current
    var number by rememberSaveable { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) { LogBuffer.log("ui", "keypad") }

    val contactsGranted = remember(refresh) {
        PermissionChecks.isGranted(context, PermissionChecks.CONTACTS)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        LogBuffer.log("permissions", "contacts=${if (granted) "granted" else "denied"}")
        refresh++
    }
    val contacts by produceState(initialValue = emptyList<ContactEntry>(), contactsGranted, refresh) {
        value = if (contactsGranted) {
            withContext(Dispatchers.IO) { directory.load() }
        } else {
            emptyList()
        }
    }
    val exactMatch = remember(contacts, number) { directory.exactMatch(contacts, number) }
    val suggestions = remember(contacts, number) { directory.search(contacts, number) }
    val sims = remember(refresh) { SimAccounts.load(context) }

    val tonePlayer = remember { TonePlayer() }
    DisposableEffect(Unit) { onDispose { tonePlayer.release() } }

    fun append(key: String) {
        if (settings.hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (settings.tonesEnabled) {
            tonePlayer.play(if (key == "+") '0' else key.firstOrNull() ?: '0')
        }
        number = (number + key).take(18)
    }

    fun loadVoicemail() {
        if (!PermissionChecks.isGranted(context, PermissionChecks.PHONE_STATE)) {
            Toast.makeText(
                context,
                "Allow Phone state to read the carrier voicemail number",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        val voicemail = readVoicemailNumber(context)
        if (voicemail.isNullOrBlank()) {
            Toast.makeText(context, "No voicemail number reported by the carrier", Toast.LENGTH_SHORT).show()
        } else {
            number = voicemail
            Toast.makeText(context, "Voicemail number loaded", Toast.LENGTH_SHORT).show()
        }
    }

    fun placeCall() {
        val message = when (val result = CallLauncher.launch(context, number)) {
            CallLauncher.Result.Dialing -> "Calling…"
            CallLauncher.Result.DialerOpened -> "Opening your current Phone app"
            CallLauncher.Result.EmergencyHandoff -> "Emergency calls stay with the system dialer"
            is CallLauncher.Result.Failed -> result.reason
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 92.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "phone",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Keypad · offline dialer",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            StatusPill(
                text = "Offline",
                tone = StatusTone.SUCCESS,
            )
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
        ) {
            Text(
                text = if (number.isEmpty()) "Enter a number" else PhoneNumber.formatForDisplay(number),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 52.dp),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 26.sp, letterSpacing = 1.2.sp),
                color = if (number.isEmpty()) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (number.isNotEmpty()) {
                TactileButton(
                    onClick = { number = number.dropLast(1) },
                    onLongClick = {
                        number = ""
                        if (settings.hapticsEnabled) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp)
                        .semantics { contentDescription = "Delete last digit, long press to clear" },
                    elevation = 4.dp,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Backspace,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Text(
            text = when {
                exactMatch != null -> exactMatch.name
                number.isEmpty() -> "Name or number · T9 search"
                else -> "Dialing number"
            },
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall,
            color = if (exactMatch != null) PhoneTheme.extra.success else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                suggestions.isNotEmpty() -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        suggestions.forEach { contact ->
                            TactileButton(
                                onClick = { number = contact.number },
                                shape = CircleShape,
                                cornerRadius = 999.dp,
                                elevation = 3.dp,
                            ) {
                                Text(
                                    text = contact.name,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                !contactsGranted && PhoneNumber.digitsOf(number).length >= 2 -> {
                    TactileButton(
                        onClick = { permissionLauncher.launch(PermissionChecks.CONTACTS) },
                        shape = CircleShape,
                        cornerRadius = 999.dp,
                        elevation = 3.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Enable contact search",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .widthIn(max = 306.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                KEYS.chunked(3).forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        rowKeys.forEach { key ->
                            KeypadButton(
                                key = key,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                                onClick = { append(key.digit) },
                                onLongClick = when (key.digit) {
                                    "0" -> ({ append("+") })
                                    "1" -> ({ loadVoicemail() })
                                    else -> null
                                },
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        sims.isEmpty() -> "No call-capable SIM reported"
                        sims.size == 1 -> sims[0].label
                        else -> "${sims.size} SIMs · ${sims.joinToString(" / ") { it.label }}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (contactsGranted) {
                        "Contact search on · calls use the system Phone app"
                    } else {
                        "Calls use the system Phone app"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TactileButton(
                onClick = ::placeCall,
                enabled = PhoneNumber.digitsOf(number).isNotEmpty(),
                modifier = Modifier
                    .size(64.dp)
                    .semantics { contentDescription = "Place call" },
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun readVoicemailNumber(context: Context): String? = runCatching {
    context.getSystemService(TelephonyManager::class.java)?.voiceMailNumber
}.getOrNull()

@Composable
private fun KeypadButton(
    key: KeypadKey,
    modifier: Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    val description = if (key.letters.isNotBlank()) {
        "Key ${key.digit}, ${key.letters}"
    } else {
        "Key ${key.digit}"
    }
    TactileButton(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier.semantics { contentDescription = description },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = key.digit,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (key.letters.isNotBlank()) {
                Text(
                    text = key.letters,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.1.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
