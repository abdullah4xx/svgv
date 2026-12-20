package com.svgv.app.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.svgv.app.R
import com.svgv.app.svg.SvgThumbnailCache
import com.svgv.app.ui.theme.AppMotion
import com.svgv.app.ui.theme.AppRadii
import com.svgv.app.ui.theme.CheckerTileDark
import com.svgv.app.ui.theme.CheckerTileLight
import com.svgv.app.ui.theme.ElevatedSurface
import com.svgv.app.ui.theme.LimeAccent
import com.svgv.app.ui.theme.SecondaryText

/**
 * Renders a real asynchronous SVG thumbnail preview from the URI with LRU caching.
 * Displays a crisp vector document fallback icon if rendering fails or while loading.
 */
@Composable
fun SvgThumbnail(
    uriString: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    cornerRadius: Dp = AppRadii.Thumbnail,
    showSubtleGrid: Boolean = true
) {
    val context = LocalContext.current
    val targetPx = 144
    val cacheKey = "$uriString@$targetPx"

    var bitmap by remember(cacheKey) { mutableStateOf<Bitmap?>(SvgThumbnailCache.get(cacheKey)) }
    var loadAttempted by remember(cacheKey) { mutableStateOf(bitmap != null) }

    LaunchedEffect(cacheKey) {
        if (bitmap == null) {
            bitmap = SvgThumbnailCache.getOrRender(context.contentResolver, uriString, targetPx)
            loadAttempted = true
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(ElevatedSurface),
        contentAlignment = Alignment.Center
    ) {
        if (showSubtleGrid && bitmap != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val tileSize = 6.dp.toPx()
                val cols = (this.size.width / tileSize).toInt() + 1
                val rows = (this.size.height / tileSize).toInt() + 1
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val color = if ((r + c) % 2 == 0) CheckerTileDark else CheckerTileLight
                        drawRect(
                            color = color,
                            topLeft = Offset(c * tileSize, r * tileSize),
                            size = Size(tileSize, tileSize)
                        )
                    }
                }
            }
        }

        Crossfade(
            targetState = bitmap,
            animationSpec = tween(durationMillis = AppMotion.ICON_TRANSITION_MS),
            label = "svg_thumbnail_crossfade"
        ) { currentBitmap ->
            if (currentBitmap != null) {
                Image(
                    bitmap = currentBitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.svg_preview_desc),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = stringResource(R.string.svg_preview_desc),
                        tint = if (loadAttempted) SecondaryText else LimeAccent.copy(alpha = 0.65f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
