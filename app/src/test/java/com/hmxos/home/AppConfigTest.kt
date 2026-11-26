package com.hmxos.home

import org.junit.Assert.assertEquals
import org.junit.Test

class AppConfigTest {
    @Test
    fun applicationIdMatchesApprovedConfiguration() {
        assertEquals("com.hmxos.home", BuildConfig.APPLICATION_ID)
    }

    @Test
    fun approvedIdentityConstantsAreStable() {
        assertEquals("com.hmxos.home", AppIdentity.APPLICATION_ID)
        assertEquals("HMX Home", AppIdentity.APP_LABEL)
    }
}
