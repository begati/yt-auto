package dev.begati.youtubeauto

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** VOICE-01..02, LINT-02..03 (spec voice-lint). */
class VoiceLintTest {
    // Each <activity>'s name and its body (self-closing ones have none), from the manifest the app ships.
    private fun activities() = Regex("""<activity\s+android:name="([^"]+)"[^>]*?(?<!/)>(.*?)</activity>""", RegexOption.DOT_MATCHES_ALL)
        .findAll(File("src/main/AndroidManifest.xml").readText()).associate { it.groupValues[1] to it.groupValues[2] }

    @Test
    fun `VOICE-01 an activity takes the voice search intent`() {
        val filters = Regex("""<intent-filter>(.*?)</intent-filter>""", RegexOption.DOT_MATCHES_ALL)
            .findAll(activities().getValue(".ShareActivity")).map { it.groupValues[1] }.toList()
        assertTrue(filters.any {
            "android.media.action.MEDIA_PLAY_FROM_SEARCH" in it && "android.intent.category.DEFAULT" in it
        })
    }

    @Test
    fun `VOICE-02 the intent's query is what the session searches, blank when there is none`() {
        assertEquals("lofi beats", voiceQuery("lofi beats"))
        assertEquals("ação & café", voiceQuery("  ação & café "))
        assertEquals("", voiceQuery(null))
        assertEquals("", voiceQuery("   "))
    }

    @Test
    fun `LINT-02 CI runs lintDebug`() {
        val run = File("../.github/workflows/ci.yml").readLines().map { it.trim() }.filter { it.startsWith("- run:") }
        assertTrue(run.toString(), run.any { "lintDebug" in it.split(' ') })
    }

    @Test
    fun `LINT-03 the Android 15 theme keeps the edge-to-edge opt-out`() {
        val v35 = File("src/main/res/values-v35/themes.xml").readText()
        assertTrue(Regex("""<style name="AppTheme" parent="@android:style/Theme.DeviceDefault">""").containsMatchIn(v35))
        assertTrue(Regex("""<item name="android:windowOptOutEdgeToEdgeEnforcement">true</item>""").containsMatchIn(v35))
        // The base theme no longer carries it (API 35 attribute, minSdk 29).
        assertTrue("windowOptOutEdgeToEdgeEnforcement" !in File("src/main/res/values/themes.xml").readText())
    }
}
