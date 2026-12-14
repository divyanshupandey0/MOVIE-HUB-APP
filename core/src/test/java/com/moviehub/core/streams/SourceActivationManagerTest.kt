package com.moviehub.core.streams

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SourceActivationManagerTest {

    @Before
    fun setUp() {
        SourceActivationManager.resetForTesting()
    }

    @Test
    fun `unconfigured PlavioHD is marked CONFIGURATION_REQUIRED and P2P ACTIVE when ready`() {
        SourceActivationManager.initializeAll(p2pReady = true, plavioHdConfigured = false)
        val sources = SourceActivationManager.sources.value
        assertEquals(SourceActivationState.ACTIVE, sources["p2p_torrent"]?.state)
        assertEquals(SourceActivationState.CONFIGURATION_REQUIRED, sources["plavio_hd"]?.state)
    }

    @Test
    fun `retry limit stops after MAX_RETRIES`() {
        assertTrue(SourceActivationManager.markTemporarilyUnavailable("s1", "Source 1", "timeout 1"))
        assertTrue(SourceActivationManager.markTemporarilyUnavailable("s1", "Source 1", "timeout 2"))
        assertFalse(SourceActivationManager.markTemporarilyUnavailable("s1", "Source 1", "timeout 3"))
    }
}
