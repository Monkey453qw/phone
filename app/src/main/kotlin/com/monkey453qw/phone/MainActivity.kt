package com.monkey453qw.phone

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.monkey453qw.phone.core.ContactsDirectory
import com.monkey453qw.phone.core.SettingsStore
import com.monkey453qw.phone.core.ThemeMode
import com.monkey453qw.phone.ui.components.TactileButton
import com.monkey453qw.phone.ui.screens.KeypadScreen
import com.monkey453qw.phone.ui.screens.SettingsScreen
import com.monkey453qw.phone.ui.theme.PhoneTheme
import androidx.compose.foundation.isSystemInDarkTheme

private enum class PhoneDestination(val label: String, val icon: ImageVector) {
    KEYPAD("Keypad", Icons.Outlined.Dialpad),
    SETTINGS("Settings", Icons.Outlined.Settings),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            val settings = remember { SettingsStore(applicationContext) }
            val dark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            PhoneTheme(darkTheme = dark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    PhoneApp(settings)
                }
            }
        }
    }
}

@Composable
private fun PhoneApp(settings: SettingsStore) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val directory = remember(context) { ContactsDirectory(context.applicationContext) }
    var destination by rememberSaveable { mutableStateOf(PhoneDestination.KEYPAD) }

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
            TactileButton(
                onClick = { onSelect(item) },
                modifier = Modifier
                    .size(48.dp)
                    .semantics {
                        contentDescription = item.label
                        this.selected = active
                    },
                elevation = if (active) 5.dp else 0.dp,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = if (active) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
