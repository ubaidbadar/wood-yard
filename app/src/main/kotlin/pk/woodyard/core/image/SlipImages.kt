package pk.woodyard.core.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.InputStream

/**
 * Shrinks a slip photo so it fits comfortably inside one Firestore document (1 MiB limit) and uploads fast
 * on a weak connection, while staying readable.
 */
object SlipImages {
    private const val MAX_SIDE_PX = 1280
    private const val MAX_BYTES = 700_000
    private const val START_QUALITY = 75
    private const val MIN_QUALITY = 40
    private const val QUALITY_STEP = 10

    /** Reads, rotates upright, scales down and compresses the image at [uri]. Call off the main thread. */
    fun compress(context: Context, uri: Uri): ByteArray {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Not an image." }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight)
        }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: error("Image could not be read.")
        val rotation = resolver.openInputStream(uri)?.use { rotationDegrees(it) } ?: 0
        val upright = rotated(decoded, rotation)
        val scaled = scaledDown(upright)
        return encode(scaled)
    }

    internal fun sampleSizeFor(width: Int, height: Int): Int {
        var sample = 1
        while (width / (sample * 2) >= MAX_SIDE_PX || height / (sample * 2) >= MAX_SIDE_PX) sample *= 2
        return sample
    }

    private fun rotationDegrees(stream: InputStream): Int {
        val orientation = ExifInterface(stream)
            .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    }

    private fun rotated(bitmap: Bitmap, degrees: Int): Bitmap {
        if (degrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun scaledDown(bitmap: Bitmap): Bitmap {
        val longest = maxOf(bitmap.width, bitmap.height)
        if (longest <= MAX_SIDE_PX) return bitmap
        val factor = MAX_SIDE_PX.toFloat() / longest
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * factor).toInt().coerceAtLeast(1),
            (bitmap.height * factor).toInt().coerceAtLeast(1),
            true,
        )
    }

    private fun encode(bitmap: Bitmap): ByteArray {
        var quality = START_QUALITY
        while (true) {
            val output = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)
            val bytes = output.toByteArray()
            if (bytes.size <= MAX_BYTES || quality <= MIN_QUALITY) return bytes
            quality -= QUALITY_STEP
        }
    }
}
