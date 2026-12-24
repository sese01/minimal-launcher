package com.seba.minimallauncher.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val MonochromeFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0f) }
)

private object IconBitmapCache {
    private val cache = HashMap<Int, ImageBitmap>()

    fun get(drawable: Drawable, px: Int = 72): ImageBitmap {
        val key = System.identityHashCode(drawable)
        cache[key]?.let { return it }
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, px, px)
        drawable.draw(canvas)
        val img = bmp.asImageBitmap()
        cache[key] = img
        return img
    }
}

@Composable
fun MonochromeAppIcon(
    drawable: Drawable?,
    contentDescription: String,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    if (drawable == null) return
    val imageBitmap = remember(drawable) { IconBitmapCache.get(drawable, 72) }
    Image(
        bitmap = imageBitmap,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        colorFilter = MonochromeFilter,
        alpha = 0.86f,
        modifier = modifier.size(size)
    )
}
