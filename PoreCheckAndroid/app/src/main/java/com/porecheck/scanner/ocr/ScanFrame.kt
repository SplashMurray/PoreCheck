package com.porecheck.scanner.ocr

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

data class PixelRect(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top

    fun contains(x: Int, y: Int): Boolean = x in left..right && y in top..bottom

    /** This rectangle after its photo of [photoWidth] by [photoHeight] is turned clockwise. */
    fun turned(photoWidth: Int, photoHeight: Int, degrees: Int): PixelRect =
        when (Math.floorMod(degrees, 360)) {
            90 -> PixelRect(photoHeight - bottom, left, photoHeight - top, right)
            180 -> PixelRect(photoWidth - right, photoHeight - bottom, photoWidth - left, photoHeight - top)
            270 -> PixelRect(top, photoWidth - right, bottom, photoWidth - left)
            else -> this
        }
}

/**
 * The on-screen scanning rectangle, in pixels of the preview it is drawn over.
 *
 * [captureTurnDegrees] is how far the capture orientation differs from the screen orientation.
 * It is not zero when auto-rotate is off and the phone is held sideways.
 */
data class ScanFrame(
    val previewWidth: Float,
    val previewHeight: Float,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val captureTurnDegrees: Int = 0
) {
    val isUsable: Boolean
        get() = previewWidth > 0 && previewHeight > 0 && right > left && bottom > top

    /**
     * Finds the part of an unrotated photo shown inside the frame. The preview fills the screen
     * by scaling the photo about its centre and cutting off whatever does not fit.
     *
     * @param area the part of the photo that the preview was taken from
     * @param imageRotationDegrees clockwise turn that makes the photo upright for its capture
     */
    fun toPhotoRect(area: PixelRect, imageRotationDegrees: Int): PixelRect {
        val rotation = Math.floorMod(imageRotationDegrees + captureTurnDegrees, 360)
        val sideways = rotation % 180 != 0
        val shownWidth = if (sideways) area.height else area.width
        val shownHeight = if (sideways) area.width else area.height

        val scale = max(previewWidth / shownWidth, previewHeight / shownHeight)
        val cutX = (shownWidth - previewWidth / scale) / 2
        val cutY = (shownHeight - previewHeight / scale) / 2
        val l = cutX + left / scale
        val t = cutY + top / scale
        val r = cutX + right / scale
        val b = cutY + bottom / scale

        fun rect(x0: Float, y0: Float, x1: Float, y1: Float): PixelRect {
            val x = floor(x0).toInt().coerceIn(0, area.width - 1)
            val y = floor(y0).toInt().coerceIn(0, area.height - 1)
            return PixelRect(
                area.left + x,
                area.top + y,
                area.left + ceil(x1).toInt().coerceIn(x + 1, area.width),
                area.top + ceil(y1).toInt().coerceIn(y + 1, area.height)
            )
        }
        val w = area.width.toFloat()
        val h = area.height.toFloat()
        return when (rotation) {
            90 -> rect(t, h - r, b, h - l)
            180 -> rect(w - r, h - b, w - l, h - t)
            270 -> rect(w - b, l, w - t, r)
            else -> rect(l, t, r, b)
        }
    }
}
