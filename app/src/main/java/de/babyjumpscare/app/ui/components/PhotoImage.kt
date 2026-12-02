package de.babyjumpscare.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import de.babyjumpscare.app.ui.theme.SurfaceHigh
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Zeigt ein bereits gespeichertes Tagesfoto oder eine frisch ausgewählte
 * Bild-URI. Die Bilder werden verkleinert dekodiert, damit auch große
 * Kamerafotos den Speicher nicht sprengen.
 */
@Composable
fun PhotoFile(
    file: File?,
    modifier: Modifier = Modifier,
    contentDescription: String? = "Tagesfoto",
) {
    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = file?.path,
        key2 = file?.lastModified(),
    ) {
        value = withContext(Dispatchers.IO) {
            file?.let { decodeFile(it) }?.asImageBitmap()
        }
    }
    PhotoContent(bitmap, modifier, contentDescription)
}

@Composable
fun PhotoUri(
    uri: Uri,
    modifier: Modifier = Modifier,
    contentDescription: String? = "Ausgewähltes Foto",
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = uri.toString(),
    ) {
        value = withContext(Dispatchers.IO) {
            decodeUri(context, uri)?.asImageBitmap()
        }
    }
    PhotoContent(bitmap, modifier, contentDescription)
}

@Composable
private fun PhotoContent(
    bitmap: ImageBitmap?,
    modifier: Modifier,
    contentDescription: String?,
) {
    if (bitmap == null) {
        Box(
            modifier = modifier.background(
                SurfaceHigh.copy(alpha = 0.6f),
                MaterialTheme.shapes.medium,
            ),
        )
    } else {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}

private fun decodeFile(file: File): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight)
    }
    val bitmap = BitmapFactory.decodeFile(file.path, options) ?: return null
    return scaleDown(bitmap)
}

private fun decodeUri(context: Context, uri: Uri): Bitmap? =
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                val longest = max(width, height)
                if (longest > DISPLAY_MAX_DIMENSION) {
                    val scale = DISPLAY_MAX_DIMENSION.toDouble() / longest
                    decoder.setTargetSize(
                        (width * scale).roundToInt().coerceAtLeast(1),
                        (height * scale).roundToInt().coerceAtLeast(1),
                    )
                }
            }
        } else {
            val options = BitmapFactory.Options()
            var decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            if (decoded != null && max(decoded.width, decoded.height) > DISPLAY_MAX_DIMENSION) {
                decoded = scaleDown(decoded)
            }
            decoded
        }
    } catch (error: Exception) {
        null
    }

private fun sampleSize(width: Int, height: Int): Int {
    var sample = 1
    while (
        width / (sample * 2) >= DISPLAY_MAX_DIMENSION ||
        height / (sample * 2) >= DISPLAY_MAX_DIMENSION
    ) {
        sample *= 2
    }
    return sample
}

private fun scaleDown(bitmap: Bitmap): Bitmap {
    val longest = max(bitmap.width, bitmap.height)
    if (longest <= DISPLAY_MAX_DIMENSION) return bitmap

    val scale = DISPLAY_MAX_DIMENSION.toFloat() / longest
    val scaled = Bitmap.createScaledBitmap(
        bitmap,
        (bitmap.width * scale).roundToInt().coerceAtLeast(1),
        (bitmap.height * scale).roundToInt().coerceAtLeast(1),
        true,
    )
    if (scaled !== bitmap) bitmap.recycle()
    return scaled
}

private const val DISPLAY_MAX_DIMENSION = 1400
