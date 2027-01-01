package dev.begati.youtubeauto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lip sync (issue #34): the picture is shown late by the chosen ms, off by default. */
class LipSyncTest {
    @Test
    fun `off by default, then 100 to 500 ms in 50 ms steps`() {
        assertEquals("0", LIP_SYNC.default)
        assertEquals(listOf(0) + (100..500 step 50), LIP_SYNC.options.keys.map { it.toInt() })
        assertEquals("0", choice(MemoryPrefs(), LIP_SYNC))
        assertEquals("300", choice(MemoryPrefs().apply { map["lipSync"] = "300" }, LIP_SYNC))
        assertEquals("0", choice(MemoryPrefs().apply { map["lipSync"] = "275" }, LIP_SYNC)) // unknown values fall back
    }

    @Test
    fun `the script reads the setting and draws over the main video only`() {
        assertTrue("yta.lipSync()" in LIP_SYNC_JS)
        assertTrue("#movie_player video" in LIP_SYNC_JS)
        assertTrue("requestVideoFrameCallback" in LIP_SYNC_JS)
        // Off restores the video as it was.
        assertTrue("removeProperty('opacity')" in LIP_SYNC_JS)
        // PR #35 review: stop() cancels the pending frame callback, and a paused video gets its current frame at once.
        assertTrue("cancelVideoFrameCallback(h)" in LIP_SYNC_JS)
        assertTrue("v.paused||v.ended||!q.length" in LIP_SYNC_JS)
    }
}
