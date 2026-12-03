package com.monkey453qw.phone.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.monkey453qw.phone.core.ContactsDirectory
import com.monkey453qw.phone.core.SettingsStore
import com.monkey453qw.phone.ui.components.TactileButton
import com.monkey453qw.phone.ui.screens.KeypadScreen
import com.monkey453qw.phone.ui.screens.SettingsScreen

enum class PhoneDestination(val label: String, val icon: ImageVector) {
    KEYPAD("Keypad", Icons.Outlined.Dialpad),
    SETTINGS("Settings", Icons.Outlined.Settings),
}

/**
 * The whole app: one destination at a time plus the floating dock that is only
 * present on primary destinations (settings is a pushed screen).
 */
@Composable
fun PhoneShell(
    settings: SettingsStore,
    initialDestination: PhoneDestination = PhoneDestination.KEYPAD,
) {
    val context = LocalContext.current
    val directory = remember(context) { ContactsDirectory(context.applicationContext) }
    var destination by rememberSaveable { mutableStateOf(initialDestination) }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = destination,
            animationSpec = tween(durationMillis = 180),
            label = "destination",
        ) { current ->
            when (current) {
                PhoneDestination.KEYPAD -> KeypadScreen(
                    settings = settings,
                    directory = directory,
                )
                PhoneDestination.SETTINGS -> SettingsScreen(
                    settings = settings,
                    onBack = { destination = PhoneDestination.KEYPAD },
                )
            }
        }

        if (destination == PhoneDestination.KEYPAD) {
            PhoneDock(
                selected = destination,
                onSelect = { destination = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun PhoneDock(
    selected: PhoneDestination,
    onSelect: (PhoneDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .shadow(10.dp, CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, CircleShape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PhoneDestination.entries.forEach { item ->
            val active = item == selected
            if (active) {
                // Raised and filled: the dock reads as a physical rocker with the
                // current screen pressed forward.
                TactileButton(
                    onClick = { onSelect(item) },
                    modifier = Modifier
                        .size(48.dp)
                        .semantics {
                            contentDescription = item.label
                            this.selected = true
                        },
                    elevation = 5.dp,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Tab) { onSelect(item) }
                        .semantics {
                            contentDescription = item.label
                            this.selected = false
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
