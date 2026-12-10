package dev.begati.youtubeauto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Fling after a drag on the car screen (spec smooth-scroll). Positive fling goes down the page. */
class SmoothScrollTest {
    @Test
    fun `SS-01 a fast swipe up off a video keeps the page going down at the host's speed`() {
        // Finger up: onScroll distances positive (page goes down). The host's sign is not trusted.
        assertEquals(3000, pageFlingY(false, false, sumX = 0f, sumY = 270f, lastDy = 108f, velocityY = 3000f))
        assertEquals(3000, pageFlingY(false, false, sumX = 0f, sumY = 270f, lastDy = 108f, velocityY = -3000f))
    }

    @Test
    fun `SS-01 a fast swipe down keeps the page going up`() {
        assertEquals(-4500, pageFlingY(false, false, sumX = 0f, sumY = 300f, lastDy = -90f, velocityY = 4500f))
        assertEquals(-4500, pageFlingY(false, false, sumX = 0f, sumY = 300f, lastDy = -90f, velocityY = -4500f))
    }

    @Test
    fun `SS-01 a drag that turns back flings the way the finger went last`() {
        // Down 200 px, then a flick up 80 px: the page keeps going down (the flick), not up (the sum).
        assertEquals(4000, pageFlingY(false, false, sumX = 0f, sumY = 280f, lastDy = 40f, velocityY = 4000f))
    }

    @Test
    fun `SS-02 a vertical swipe on the video page flings too`() {
        // On a video with a known duration a vertical drag is not a seek, so the page scrolls and flings.
        assertFalse(dragSeeks(onWatch = true, durationMs = 600_000, dx = 3f, dy = 40f))
        assertEquals(2000, pageFlingY(false, false, sumX = 3f, sumY = 120f, lastDy = 40f, velocityY = 2000f))
    }

    @Test
    fun `SS-05 no fling after a drag that sought the video`() {
        assertEquals(0, pageFlingY(dragSeeking = true, dragChips = false, sumX = 300f, sumY = 5f, lastDy = 5f, velocityY = 6000f))
    }

    @Test
    fun `SS-06 no fling after a drag that scrolled the chips`() {
        assertEquals(0, pageFlingY(dragSeeking = false, dragChips = true, sumX = 300f, sumY = 5f, lastDy = 5f, velocityY = 6000f))
    }

    @Test
    fun `edge no fling when the drag never moved the page vertically`() {
        assertEquals(0, pageFlingY(dragSeeking = null, dragChips = false, sumX = 0f, sumY = 0f, lastDy = 0f, velocityY = 5000f))
    }

    @Test
    fun `edge no fling after a mostly sideways drag with a little vertical jitter`() {
        assertEquals(0, pageFlingY(false, false, sumX = 300f, sumY = 2f, lastDy = 2f, velocityY = 800f))
    }
}
