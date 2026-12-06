package dev.begati.youtubeauto

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** AUTO-01..07 (spec autoplay-setting). */
class AutoplayTest {
    @Test
    fun `AUTO-01 the autoplay setting follows fullscreen in Playback and is on by default`() {
        val playback = PHONE_GROUPS.single { it.first == R.string.group_playback }.second
        assertEquals(playback.indexOf("fullscreen") + 1, playback.indexOf("autoplay"))
        assertEquals(R.string.flag_autoplay, FLAGS.single { it.key == "autoplay" }.title)
        assertTrue(flag(MemoryPrefs(), "autoplay"))
        assertEquals(R.string.summary_autoplay, SWITCH_SUMMARIES["autoplay"])
    }

    @Test
    fun `AUTO-07 the autoplay labels exist in every language`() {
        val pt = File("src/main/res/values-pt/strings.xml").readText()
        assertTrue(pt.contains("<string name=\"flag_autoplay\">Reproduzir o próximo vídeo</string>"))
        for (dir in File("src/main/res").listFiles()!!.filter { it.name.startsWith("values") && File(it, "strings.xml").exists() }) {
            val s = File(dir, "strings.xml").readText()
            assertTrue(dir.name, Regex("<string name=\"flag_autoplay\">[^<]+</string>").containsMatchIn(s))
            assertTrue(dir.name, Regex("<string name=\"summary_autoplay\">[^<]+</string>").containsMatchIn(s))
        }
    }
}
