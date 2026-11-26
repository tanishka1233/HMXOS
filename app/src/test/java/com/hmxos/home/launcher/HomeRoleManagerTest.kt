package com.hmxos.home.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeRoleManagerTest {

    private class FakeBackend(
        var snapshot: HomeRoleSnapshot,
        var requestLaunchSucceeds: Boolean = true,
    ) : HomeRoleBackend {
        var requestCalls: Int = 0
            private set

        override fun snapshot(): HomeRoleSnapshot = snapshot

        override fun requestRole(): Boolean {
            requestCalls++
            return requestLaunchSucceeds
        }
    }

    private fun availableRole(held: Boolean) = HomeRoleSnapshot(
        roleManagerSupported = true,
        roleAvailable = true,
        roleHeld = held,
        legacyDefault = false,
    )

    @Test
    fun roleHeldIsReportedAsDefault() {
        val manager = HomeRoleManager(FakeBackend(availableRole(held = true)))
        manager.refresh()
        assertTrue(manager.state.value.isDefault)
        assertFalse(manager.canRequestRole())
    }

    @Test
    fun unsupportedRoleManagerNeverRequests() {
        val backend = FakeBackend(
            HomeRoleSnapshot(
                roleManagerSupported = false,
                roleAvailable = false,
                roleHeld = false,
                legacyDefault = false,
            ),
        )
        val manager = HomeRoleManager(backend)
        manager.refresh()
        assertFalse(manager.state.value.supported)
        assertFalse(manager.canRequestRole())
        assertFalse(manager.requestRole())
        assertEquals(0, backend.requestCalls)
    }

    @Test
    fun legacyDefaultIsUsedWhenRoleManagerIsUnavailable() {
        val backend = FakeBackend(
            HomeRoleSnapshot(
                roleManagerSupported = false,
                roleAvailable = false,
                roleHeld = false,
                legacyDefault = true,
            ),
        )
        val manager = HomeRoleManager(backend)
        manager.refresh()
        assertTrue(manager.state.value.isDefault)
        assertFalse(manager.canRequestRole())
    }

    @Test
    fun unavailableRoleIsNotRequestable() {
        val backend = FakeBackend(
            HomeRoleSnapshot(
                roleManagerSupported = true,
                roleAvailable = false,
                roleHeld = false,
                legacyDefault = false,
            ),
        )
        val manager = HomeRoleManager(backend)
        manager.refresh()
        assertFalse(manager.canRequestRole())
        assertFalse(manager.requestRole())
        assertEquals(0, backend.requestCalls)
    }

    @Test
    fun secondRequestIsBlockedWhileFirstIsPending() {
        val backend = FakeBackend(availableRole(held = false))
        val manager = HomeRoleManager(backend)
        manager.refresh()
        assertTrue(manager.requestRole())
        assertFalse(manager.requestRole())
        assertEquals(1, backend.requestCalls)
    }

    @Test
    fun cancelledRequestDoesNotChangeDefaultState() {
        val backend = FakeBackend(availableRole(held = false))
        val manager = HomeRoleManager(backend)
        manager.refresh()
        assertTrue(manager.requestRole())
        manager.onRequestResult(granted = false)
        assertFalse(manager.state.value.isDefault)
        assertTrue(manager.state.value.cancelled)
        assertFalse(manager.state.value.denied)
    }

    @Test
    fun grantedResultStillRequiresVerifiedPlatformState() {
        // Simulates an OEM dialog that reports RESULT_OK without changing the role.
        val backend = FakeBackend(availableRole(held = false))
        val manager = HomeRoleManager(backend)
        manager.refresh()
        assertTrue(manager.requestRole())
        manager.onRequestResult(granted = true)
        assertFalse(manager.state.value.isDefault)
        assertTrue(manager.state.value.denied)
        assertTrue(manager.state.value.message!!.contains("system did not apply"))
    }

    @Test
    fun verifiedGrantIsReportedOnlyAfterRefresh() {
        val backend = FakeBackend(availableRole(held = false))
        val manager = HomeRoleManager(backend)
        manager.refresh()
        assertTrue(manager.requestRole())

        backend.snapshot = availableRole(held = true)
        manager.onRequestResult(granted = true)

        assertTrue(manager.state.value.isDefault)
        assertFalse(manager.state.value.denied)
    }

    @Test
    fun failedLaunchLeavesStateUntouchedAndExplainsWhy() {
        val backend = FakeBackend(availableRole(held = false), requestLaunchSucceeds = false)
        val manager = HomeRoleManager(backend)
        manager.refresh()
        assertFalse(manager.requestRole())
        assertFalse(manager.state.value.requestInProgress)
        assertFalse(manager.state.value.isDefault)
        assertTrue(manager.state.value.message!!.contains("system settings"))
    }
}
