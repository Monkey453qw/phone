package com.monkey453qw.phone

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the promise in README and docs/PRIVACY.md: this app cannot reach the
 * network because it never asks for the permission. Android merges permissions
 * from libraries, so the check runs on the source manifest here and on the
 * merged manifest in CI.
 */
class ManifestTest {

    private val manifest = File("src/main/AndroidManifest.xml")

    @Test
    fun `source manifest exists`() {
        assertTrue("AndroidManifest.xml missing at ${manifest.absolutePath}", manifest.exists())
    }

    @Test
    fun `manifest declares no INTERNET permission`() {
        val text = manifest.readText()
        assertFalse(
            "android.permission.INTERNET must never appear in the manifest",
            text.contains("android.permission.INTERNET"),
        )
        assertFalse(
            "ACCESS_NETWORK_STATE is pointless without a network stack",
            text.contains("android.permission.ACCESS_NETWORK_STATE"),
        )
    }

    @Test
    fun `core permissions stay declared`() {
        val text = manifest.readText()
        listOf(
            "android.permission.READ_CONTACTS",
            "android.permission.READ_PHONE_STATE",
            "android.permission.CALL_PHONE",
        ).forEach { permission ->
            assertTrue("missing $permission", text.contains(permission))
        }
    }
}
