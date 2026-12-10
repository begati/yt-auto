package dev.begati.youtubeauto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Fling on the home stopping at a row (spec row-snap). Rows as measured on the DHU: 62, 412, 761, 1111, Shorts 1460, 1806. */
class RowSnapTest {
    private fun home(y: Int, max: Int = 5400, path: String = "/") =
        """{"p":"$path","y":$y,"m":$max,"r":[62,62,412,412,761,761,1111,1111,1460,1806,1806]}"""

    @Test
    fun `SNAP-01 a fling down the page stops with a row where the first row sits at the top`() {
        // From 0 the free fling would stop at 760: rows stop at 0, 350, 699, 1049, 1398, 1744; nearest is 699.
        assertEquals(699, rowSnap(home(0), freePx = 760, density = 1f))
    }

    @Test
    fun `SNAP-01 the stop is in surface px at another density`() {
        // Same page at density 2: the free fling of 1520 px is 760 page px, the stop 699 page px is 1398 px.
        assertEquals(1398, rowSnap(home(0), freePx = 1520, density = 2f))
    }

    @Test
    fun `SNAP-02 a fling up the page stops at a row`() {
        // From 1100 the free fling would stop at 1100 - 300 = 800: rows above are 1049, 699, 350, 0; nearest is 699.
        assertEquals(699 - 1100, rowSnap(home(1100), freePx = -300, density = 1f))
    }

    @Test
    fun `SNAP-02 a fling up near the top stops at the top of the page`() {
        assertEquals(-200, rowSnap(home(200), freePx = -900, density = 1f))
    }

    @Test
    fun `SNAP-03 a weak fling still goes to the next row`() {
        // From a row (350) a fling of 40 px would stop at 390; the next row down is 699.
        assertEquals(349, rowSnap(home(350), freePx = 40, density = 1f))
        // And up: from 699 a fling of -40 goes to 350.
        assertEquals(-349, rowSnap(home(699), freePx = -40, density = 1f))
    }

    @Test
    fun `SNAP-04 a strong fling stops at the row nearest where it would stop`() {
        // From 0 a fling to 1500 passes three rows; the nearest stop is the Shorts shelf at 1398.
        assertEquals(1398, rowSnap(home(0), freePx = 1500, density = 1f))
    }

    @Test
    fun `SNAP-05 no snap off the home`() {
        assertNull(rowSnap(home(0, path = "/feed/subscriptions"), freePx = 760, density = 1f))
        assertNull(rowSnap(home(0, path = "/watch"), freePx = 760, density = 1f))
    }

    @Test
    fun `SNAP-07 no snap when the rows cannot be read`() {
        assertNull(rowSnap(null, freePx = 760, density = 1f))
        assertNull(rowSnap("null", freePx = 760, density = 1f))
        assertNull(rowSnap("""{"p":"/","y":0,"m":5400,"r":[]}""", freePx = 760, density = 1f))
        assertNull(rowSnap("""{"p":"/","m":5400,"r":[62,412]}""", freePx = 760, density = 1f))
    }

    @Test
    fun `edge a row past the page's end stops at the end`() {
        // Page ends at 1500: from 1100 a fling to 1800 would pick 1744, clamped to 1500.
        assertEquals(400, rowSnap(home(1100, max = 1500), freePx = 700, density = 1f))
    }

    @Test
    fun `edge a weak fling from a row never stays put`() {
        // Already at a row (699) and a 1 px fling: goes on to 1049, never returns 0.
        assertEquals(350, rowSnap(home(699), freePx = 1, density = 1f))
    }

    @Test
    fun `edge no row further down frees the fling`() {
        assertNull(rowSnap(home(1744), freePx = 500, density = 1f))
    }
}
