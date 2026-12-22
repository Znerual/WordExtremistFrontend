package com.laurenz.wordextremist

import com.laurenz.wordextremist.auth.DeviceIdentity
import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceIdentityTest {
    private fun resolve(storedId: String?, hasStoredPassword: Boolean, androidId: String? = "android-id") =
        DeviceIdentity.resolveClientId(storedId, hasStoredPassword, { androidId }, { "random-id" })

    @Test
    fun newInstallationDoesNotUseAndroidId() {
        assertEquals("random-id", resolve(storedId = null, hasStoredPassword = false))
    }

    @Test
    fun upgradedInstallationKeepsItsAccount() {
        assertEquals("android-id", resolve(storedId = null, hasStoredPassword = true))
    }

    @Test
    fun savedIdIsReused() {
        assertEquals("saved-id", resolve(storedId = "saved-id", hasStoredPassword = true))
    }

    @Test
    fun missingAndroidIdFallsBackToRandomId() {
        assertEquals("random-id", resolve(storedId = null, hasStoredPassword = true, androidId = null))
    }
}
