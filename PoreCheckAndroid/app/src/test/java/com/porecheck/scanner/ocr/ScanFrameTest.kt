package com.porecheck.scanner.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScanFrameTest {
    /** Rotates a buffer point clockwise, then scales and centres it as the preview does. */
    private fun toPreview(x: Float, y: Float, w: Int, h: Int, rotation: Int, vw: Float, vh: Float): Pair<Float, Float> {
        val (ux, uy) = when (rotation) {
            90 -> h - y to x
            180 -> w - x to h - y
            270 -> y to w - x
            else -> x to y
        }
        val uw = if (rotation % 180 == 0) w else h
        val uh = if (rotation % 180 == 0) h else w
        val scale = maxOf(vw / uw, vh / uh)
        return (ux * scale + (vw - uw * scale) / 2) to (uy * scale + (vh - uh * scale) / 2)
    }

    @Test
    fun croppedCornersLandOnTheDrawnRectangleInEveryRotation() {
        // Deliberately off-centre, so a flipped or swapped axis fails.
        val frame = ScanFrame(1080f, 2400f, 100f, 500f, 900f, 1100f)
        for (rotation in listOf(0, 90, 180, 270)) {
            val rect = frame.toPhotoRect(PixelRect(0, 0, 4000, 3000), rotation)
            val a = toPreview(rect.left.toFloat(), rect.top.toFloat(), 4000, 3000, rotation, 1080f, 2400f)
            val b = toPreview(rect.right.toFloat(), rect.bottom.toFloat(), 4000, 3000, rotation, 1080f, 2400f)
            assertEquals("left at $rotation", 100f, minOf(a.first, b.first), 2f)
            assertEquals("right at $rotation", 900f, maxOf(a.first, b.first), 2f)
            assertEquals("top at $rotation", 500f, minOf(a.second, b.second), 2f)
            assertEquals("bottom at $rotation", 1100f, maxOf(a.second, b.second), 2f)
        }
    }

    @Test
    fun centredPortraitFrameExcludesTextAboveIt() {
        // Portrait phone with a sideways sensor: buffer x runs down the screen.
        val rect = ScanFrame(1080f, 2400f, 54f, 850f, 1026f, 1550f)
            .toPhotoRect(PixelRect(0, 0, 4000, 3000), 90)
        assertEquals(4000 * 850 / 2400, rect.left, 2)
        assertEquals(4000 * 1550 / 2400, rect.right, 2)
        assertEquals(3000, rect.top + rect.bottom)
    }

    @Test
    fun alreadyCroppedPhotoGivesTheSameRegion() {
        val frame = ScanFrame(1080f, 2400f, 54f, 850f, 1026f, 1550f)
        val full = frame.toPhotoRect(PixelRect(0, 0, 4000, 3000), 90)
        val visible = frame.toPhotoRect(PixelRect(0, 600, 4000, 2400), 90)
        listOf(
            full.left to visible.left, full.top to visible.top,
            full.right to visible.right, full.bottom to visible.bottom
        ).forEach { (a, b) -> assertEquals(a, b, 2) }
    }

    @Test
    fun sidewaysPhoneWithRotationLockedReadsTheSameRegion() {
        val upright = ScanFrame(1080f, 2400f, 100f, 500f, 900f, 1100f)
        val area = PixelRect(0, 0, 4000, 3000)
        // The capture reports 0 degrees when the phone is turned, but the screen still needs 90.
        assertEquals(upright.toPhotoRect(area, 90), upright.copy(captureTurnDegrees = 90).toPhotoRect(area, 0))
        assertEquals(upright.toPhotoRect(area, 90), upright.copy(captureTurnDegrees = -90).toPhotoRect(area, 180))
    }

    @Test
    fun uprightRegionMatchesTheDrawnRectangleInEveryRotation() {
        val frame = ScanFrame(1080f, 2400f, 100f, 500f, 900f, 1100f)
        for (rotation in listOf(0, 90, 180, 270)) {
            val region = frame.toPhotoRect(PixelRect(0, 0, 4000, 3000), rotation).turned(4000, 3000, rotation)
            val w = if (rotation % 180 == 0) 4000 else 3000
            val h = if (rotation % 180 == 0) 3000 else 4000
            val scale = maxOf(1080f / w, 2400f / h)
            fun x(v: Int) = v * scale + (1080f - w * scale) / 2
            fun y(v: Int) = v * scale + (2400f - h * scale) / 2
            assertEquals(100f, x(region.left), 2f)
            assertEquals(500f, y(region.top), 2f)
            assertEquals(900f, x(region.right), 2f)
            assertEquals(1100f, y(region.bottom), 2f)
        }
    }

    @Test
    fun frameOutsideThePhotoStaysWithinBounds() {
        val rect = ScanFrame(100f, 100f, -50f, -50f, 500f, 500f).toPhotoRect(PixelRect(0, 0, 40, 30), 0)
        assertTrue(rect.left >= 0 && rect.top >= 0 && rect.right <= 40 && rect.bottom <= 30)
        assertTrue(rect.width > 0 && rect.height > 0)
    }

    private fun assertEquals(expected: Int, actual: Int, tolerance: Int) =
        assertEquals(expected.toFloat(), actual.toFloat(), tolerance.toFloat())
}
