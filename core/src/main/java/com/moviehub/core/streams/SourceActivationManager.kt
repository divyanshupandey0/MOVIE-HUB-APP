package com.moviehub.core.streams

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class SourceActivationState {
    INITIALIZING,
    VERIFYING,
    ACTIVE,
    TEMPORARILY_UNAVAILABLE,
    CONFIGURATION_REQUIRED,
    DISABLED
}

data class ManagedSourceStatus(
    val id: String,
    val displayName: String,
    val state: SourceActivationState,
    val detail: String = "",
    val retryCount: Int = 0
)

/**
 * Coordinates automatic initialization and verification of streaming sources
 * without fabricating endpoints or falsely marking unconfigured sources ACTIVE.
 */
object SourceActivationManager {

    private const val MAX_RETRIES = 2

    private val _sources = MutableStateFlow<Map<String, ManagedSourceStatus>>(emptyMap())
    val sources: StateFlow<Map<String, ManagedSourceStatus>> = _sources.asStateFlow()

    @Volatile
    private var initialized = false

    fun initializeAll(
        p2pReady: Boolean,
        plavioHdConfigured: Boolean,
        plavioHdEndpoint: String? = null
    ) {
        if (initialized) return
        initialized = true

        updateSource(
            ManagedSourceStatus(
                id = "p2p_torrent",
                displayName = "P2P Torrent Engine",
                state = if (p2pReady) SourceActivationState.ACTIVE else SourceActivationState.TEMPORARILY_UNAVAILABLE,
                detail = if (p2pReady) "Initialized and ready" else "P2P engine unavailable"
            )
        )

        if (plavioHdConfigured && !plavioHdEndpoint.isNullOrBlank()) {
            updateSource(
                ManagedSourceStatus(
                    id = "plavio_hd",
                    displayName = "PlavioHD",
                    state = SourceActivationState.VERIFYING,
                    detail = "Verifying configured endpoint"
                )
            )
        } else {
            updateSource(
                ManagedSourceStatus(
                    id = "plavio_hd",
                    displayName = "PlavioHD",
                    state = SourceActivationState.CONFIGURATION_REQUIRED,
                    detail = "Official PlavioHD API endpoint and credentials are not configured"
                )
            )
        }
    }

    fun markActive(id: String, displayName: String, detail: String = "Verified") {
        updateSource(ManagedSourceStatus(id, displayName, SourceActivationState.ACTIVE, detail))
    }

    fun markTemporarilyUnavailable(id: String, displayName: String, detail: String): Boolean {
        val current = _sources.value[id]
        val nextRetry = (current?.retryCount ?: 0) + 1
        updateSource(
            ManagedSourceStatus(
                id = id,
                displayName = displayName,
                state = SourceActivationState.TEMPORARILY_UNAVAILABLE,
                detail = detail,
                retryCount = nextRetry
            )
        )
        return nextRetry <= MAX_RETRIES
    }

    fun resetForTesting() {
        initialized = false
        _sources.value = emptyMap()
    }

    private fun updateSource(status: ManagedSourceStatus) {
        _sources.update { current -> current + (status.id to status) }
    }
}
