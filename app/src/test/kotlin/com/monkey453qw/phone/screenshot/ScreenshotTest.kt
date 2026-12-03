package com.monkey453qw.phone.screenshot

import android.content.Context
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.monkey453qw.phone.core.ContactsDirectory
import com.monkey453qw.phone.core.SettingsStore
import com.monkey453qw.phone.ui.screens.KeypadScreen
import com.monkey453qw.phone.ui.screens.SettingsScreen
import com.monkey453qw.phone.ui.theme.PhoneTheme
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the real screens with Robolectric and writes the PNGs used in the
 * README and docs. Not a visual regression suite (no golden comparison); it is
 * the only way to capture screenshots without a device in CI.
 *
 * Regenerate with:
 *   ./gradlew :app:testDebugUnitTest --tests '*ScreenshotTest*'
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    /**
     * Robolectric's native graphics runtime ships x86_64 binaries only, so the
     * capture is skipped when the suite runs on an ARM host. CI is x86_64 and
     * is the canonical place these PNGs are produced.
     */
    @Before
    fun requireNativeGraphicsHost() {
        val arch = System.getProperty("os.arch").orEmpty()
        assumeTrue("native graphics unavailable on ${arch}", arch == "amd64" || arch == "x86_64")
    }

    @Test
    fun keypadWithNumberLight() {
        captureKeypad("keypad-light", dark = false)
    }

    @Test
    fun keypadWithNumberDark() {
        captureKeypad("keypad-dark", dark = true)
    }

    @Test
    fun settingsLight() {
        captureSettings("settings-light", dark = false)
    }

    @Test
    fun settingsDark() {
        captureSettings("settings-dark", dark = true)
    }

    private fun captureKeypad(name: String, dark: Boolean) {
        compose.setContent {
            PhoneTheme(darkTheme = dark) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    KeypadScreen(
                        settings = SettingsStore(context),
                        directory = ContactsDirectory(context),
                    )
                }
            }
        }
        // Type a real-looking number through the UI so the capture shows the
        // formatted display line and the active call button, not an empty shell.
        listOf(
            "Key 9, WXYZ",
            "Key 8, TUV",
            "Key 7, PQRS",
            "Key 6, MNO",
            "Key 5, JKL",
            "Key 4, GHI",
            "Key 3, DEF",
            "Key 2, ABC",
            "Key 1, VM",
            "Key 0, +",
        ).forEach { key ->
            compose.onNodeWithContentDescription(key)
                .performSemanticsAction(SemanticsActions.OnClick)
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("$OUTPUT_DIR/$name.png")
    }

    private fun captureSettings(name: String, dark: Boolean) {
        compose.setContent {
            PhoneTheme(darkTheme = dark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    SettingsScreen(
                        settings = SettingsStore(context),
                        onBack = {},
                    )
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("$OUTPUT_DIR/$name.png")
    }

    private companion object {
        const val OUTPUT_DIR = "../docs/screenshots"
    }
}
