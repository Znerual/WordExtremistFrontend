package com.laurenz.wordextremist.auth

/**
 * Chooses the ID this installation logs in with.
 *
 * The server account is bound to the ID and to a password that only this installation knows.
 * ANDROID_ID survives a reinstall but the password does not, which locked reinstalled apps out.
 * New installations therefore use a random ID that is lost together with the password.
 */
object DeviceIdentity {

    /**
     * @param storedId the ID saved by an earlier login, if any.
     * @param hasStoredPassword true for installations that registered before IDs were saved;
     * their account is bound to ANDROID_ID.
     */
    fun resolveClientId(
        storedId: String?,
        hasStoredPassword: Boolean,
        androidId: () -> String?,
        newId: () -> String
    ): String {
        if (!storedId.isNullOrEmpty()) return storedId
        val legacyId = if (hasStoredPassword) androidId() else null
        return if (legacyId.isNullOrEmpty()) newId() else legacyId
    }
}
