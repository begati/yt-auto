package dev.begati.youtubeauto

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Instrument cluster (issue #36): the next turn, else what is playing, never the video. */
class ClusterTest {
    private val turn = NavInstruction("200 m", "Vire à direita na R. A")

    @Test
    fun `the next turn wins over what is playing`() {
        assertEquals(ClusterContent.Turn(turn), clusterContent(turn, "Video", "Channel"))
    }

    @Test
    fun `no route shows the title and channel, nothing playing shows the icon`() {
        assertEquals(ClusterContent.NowPlaying("Video", "Channel"), clusterContent(null, "Video", "Channel"))
        assertEquals(ClusterContent.NowPlaying("Video", ""), clusterContent(null, "Video", null))
        assertEquals(ClusterContent.Idle, clusterContent(null, " ", "Channel"))
        assertEquals(ClusterContent.Idle, clusterContent(null, null, null))
    }

    @Test
    fun `the car app service declares cluster support`() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertTrue("androidx.car.app.category.FEATURE_CLUSTER" in manifest)
    }
}
