package com.viperplayer.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaIdRoutingTest {

    @Test
    fun embeddedLocalServiceIdMapsToLocalMediaId() {
        val id = MediaId.from("com.viperplayer.local", "content://media/external/audio/media/42")

        assertTrue(id is MediaId.Local)
        assertEquals("com.viperplayer.local", id.routingPluginId)
    }

    @Test
    fun localMediaIdRoutesToTheRegisteredEmbeddedService() {
        val id = MediaId.Local("content://media/external/audio/media/42")

        assertEquals("com.viperplayer.local", id.routingPluginId)
    }

    @Test
    fun legacyLocalPluginIdStillMapsToLocalMediaId() {
        val id = MediaId.from("local", "content://media/external/audio/media/42")

        assertTrue(id is MediaId.Local)
        assertEquals("com.viperplayer.local", id.routingPluginId)
    }
    @Test
    fun remotePluginIdIsNotRewritten() {
        val id = MediaId.from("example.streaming", "track-123")

        assertTrue(id is MediaId.Plugin)
        assertEquals("example.streaming", id.routingPluginId)
    }
}
