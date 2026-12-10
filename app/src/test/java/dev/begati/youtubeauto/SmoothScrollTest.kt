package dev.begati.youtubeauto

import org.junit.Assert.assertEquals
import org.junit.Test

/** Fling after a drag on the car screen (spec smooth-scroll). Positive fling goes down the page. */
class SmoothScrollTest {
    @Test
    fun `SS-01 a fast swipe up off a video keeps the page going down at the host's speed`() {
        // Finger up: onScroll distances positive (page goes down). The host's sign is not trusted.
        assertEquals(3000, pageFlingY(dragSeeking = false, dragChips = false, dragDy = 270f, velocityY = 3000f))
        assertEquals(3000, pageFlingY(dragSeeking = false, dragChips = false, dragDy = 270f, velocityY = -3000f))
    }

    @Test
    fun `SS-01 a fast swipe down keeps the page going up`() {
        assertEquals(-4500, pageFlingY(dragSeeking = false, dragChips = false, dragDy = -300f, velocityY = 4500f))
        assertEquals(-4500, pageFlingY(dragSeeking = false, dragChips = false, dragDy = -300f, velocityY = -4500f))
    }

    @Test
    fun `SS-02 a vertical swipe on the video page flings too`() {
        // On a video a vertical drag is not seeking (dragSeeking false): the page scrolls and flings.
        assertEquals(2000, pageFlingY(dragSeeking = false, dragChips = false, dragDy = 120f, velocityY = 2000f))
    }

    @Test
    fun `SS-05 no fling after a drag that sought the video`() {
        assertEquals(0, pageFlingY(dragSeeking = true, dragChips = false, dragDy = 5f, velocityY = 6000f))
    }

    @Test
    fun `SS-06 no fling after a drag that scrolled the chips`() {
        assertEquals(0, pageFlingY(dragSeeking = false, dragChips = true, dragDy = 5f, velocityY = 6000f))
    }

    @Test
    fun `edge no fling when the drag never moved the page vertically`() {
        // A fling with no vertical drag behind it (no onScroll, or only sideways) leaves the page where it is.
        assertEquals(0, pageFlingY(dragSeeking = null, dragChips = false, dragDy = 0f, velocityY = 5000f))
    }
}
