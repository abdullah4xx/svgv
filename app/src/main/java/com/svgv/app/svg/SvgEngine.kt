package com.svgv.app.svg

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.RectF
import android.net.Uri
import com.caverock.androidsvg.PreserveAspectRatio
import com.caverock.androidsvg.SVG
import com.caverock.androidsvg.SVGExternalFileResolver
import com.caverock.androidsvg.SVGParseException
import com.svgv.app.data.model.SvgLoadError
import com.svgv.app.data.model.SvgLoadResult
import com.svgv.app.data.model.SvgMetadata
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.InputStream
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Local, offline SVG rendering engine powered by AndroidSVG.
 * Security guarantees:
 * - Blocks all external resource resolution (images, stylesheets, fonts).
 * - Does not execute JavaScript.
 * - Enforces a strict byte-size limit to avoid OOM on malicious/huge files.
 */
object SvgEngine {

    const val MAX_SVG_BYTES: Long = 15L * 1024L * 1024L // 15 MB safety guard
    private const val DEFAULT_VIEWPORT_SIZE = 512f

    private val defsBlockRegex = Regex(
        "<defs\\b[^>]*>.*?</defs>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val elementTagRegex = Regex(
        "<(path|rect|circle|ellipse|line|polygon|polyline|text|image|use)\\b",
        RegexOption.IGNORE_CASE
    )
    private val maskOrClipRegex = Regex("<(mask|clipPath|filter)\\b", RegexOption.IGNORE_CASE)
    private val unsupportedFeatureRegex = Regex(
        "<(script|foreignObject|feGaussianBlur|feDropShadow)\\b",
        RegexOption.IGNORE_CASE
    )

    private val blockingExternalResolver = object : SVGExternalFileResolver() {
        override fun resolveImage(filename: String?): Bitmap? = null
        override fun resolveFont(
            fontFamily: String?,
            fontWeight: Int,
            fontStyle: String?
        ): android.graphics.Typeface? = null
        override fun resolveCSSStyleSheet(url: String?): String? = null
        override fun isFormatSupported(mimeType: String?): Boolean = false
    }

    init {
        try {
            SVG.registerExternalFileResolver(blockingExternalResolver)
        } catch (_: Throwable) {
            // Safe fallback if initialized twice or in restricted test runners
        }
    }

    fun loadFromUri(contentResolver: ContentResolver, uri: Uri): SvgLoadResult {
        return try {
            // Best-effort check via AssetFileDescriptor when available
            try {
                contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    val declaredLength = afd.length
                    if (declaredLength > MAX_SVG_BYTES) {
                        return SvgLoadResult.Error(SvgLoadError.FileTooLarge)
                    }
                }
            } catch (_: SecurityException) {
                return SvgLoadResult.Error(SvgLoadError.PermissionLost)
            } catch (_: FileNotFoundException) {
                return SvgLoadResult.Error(SvgLoadError.PermissionLost)
            } catch (_: Throwable) {
                // Some providers return -1 or throw on openAssetFileDescriptor; fall through to stream
            }

            val inputStream = contentResolver.openInputStream(uri)
                ?: return SvgLoadResult.Error(SvgLoadError.PermissionLost)
            val bytes = inputStream.use { stream ->
                readBoundedBytes(stream, MAX_SVG_BYTES)
            } ?: return SvgLoadResult.Error(SvgLoadError.FileTooLarge)

            parseSvgBytes(bytes)
        } catch (_: SecurityException) {
            SvgLoadResult.Error(SvgLoadError.PermissionLost)
        } catch (_: FileNotFoundException) {
            SvgLoadResult.Error(SvgLoadError.PermissionLost)
        } catch (_: OutOfMemoryError) {
            SvgLoadResult.Error(SvgLoadError.FileTooLarge)
        } catch (t: Throwable) {
            SvgLoadResult.Error(SvgLoadError.Unknown(t.message))
        }
    }

    fun parseSvgBytes(bytes: ByteArray): SvgLoadResult {
        if (bytes.isEmpty()) {
            return SvgLoadResult.Error(SvgLoadError.EmptyFile)
        }
        if (bytes.size.toLong() > MAX_SVG_BYTES) {
            return SvgLoadResult.Error(SvgLoadError.FileTooLarge)
        }

        val rawText = try {
            bytes.toString(Charsets.UTF_8)
        } catch (_: Throwable) {
            ""
        }
        if (rawText.isBlank() || !rawText.contains("<svg", ignoreCase = true)) {
            return SvgLoadResult.Error(SvgLoadError.Malformed("Missing <svg> root element"))
        }

        return try {
            val sanitizedText = SvgCssSanitizer.sanitize(rawText)
            val inputBytes = if (sanitizedText === rawText) {
                bytes
            } else {
                sanitizedText.toByteArray(Charsets.UTF_8)
            }
            val svg = SVG.getFromInputStream(ByteArrayInputStream(inputBytes))
                ?: return SvgLoadResult.Error(SvgLoadError.Malformed("Parser returned null"))

            val viewBox = svg.documentViewBox
            val rawW = svg.documentWidth
            val rawH = svg.documentHeight

            val width = when {
                rawW.isFinite() && rawW > 0f -> rawW
                viewBox != null && viewBox.width() > 0f -> viewBox.width()
                else -> DEFAULT_VIEWPORT_SIZE
            }
            val height = when {
                rawH.isFinite() && rawH > 0f -> rawH
                viewBox != null && viewBox.height() > 0f -> viewBox.height()
                else -> DEFAULT_VIEWPORT_SIZE
            }

            if (viewBox == null && width > 0f && height > 0f) {
                svg.setDocumentViewBox(0f, 0f, width, height)
            }
            svg.setDocumentWidth(width)
            svg.setDocumentHeight(height)
            svg.documentPreserveAspectRatio = PreserveAspectRatio.LETTERBOX

            val withoutDefs = rawText.replace(defsBlockRegex, "")
            val elementCount = elementTagRegex.findAll(withoutDefs).count()
            val hasComplex = maskOrClipRegex.containsMatchIn(rawText)
            val unsupportedMatches = unsupportedFeatureRegex.findAll(rawText)
                .map { it.groupValues[1].lowercase(Locale.US) }
                .distinct()
                .toList()

            val isAnimated = SvgAnimationHelper.isAnimated(rawText)
            val animatedHtml = if (isAnimated) {
                SvgAnimationHelper.buildSafeAnimatedHtml(rawText)
            } else {
                null
            }

            val warning = if (unsupportedMatches.isNotEmpty()) {
                val label = unsupportedMatches.joinToString(", ")
                "Contains features that may be ignored ($label)."
            } else null

            val viewBoxText = viewBox?.let {
                "${formatNum(it.left)} ${formatNum(it.top)} ${formatNum(it.width())} ${formatNum(it.height())}"
            }

            val metadata = SvgMetadata(
                displayWidth = if (rawW.isFinite() && rawW > 0f) rawW else width,
                displayHeight = if (rawH.isFinite() && rawH > 0f) rawH else height,
                viewBoxText = viewBoxText,
                aspectRatioText = formatAspectRatio(width, height),
                mimeType = "image/svg+xml",
                elementCount = elementCount,
                hasWarnings = warning != null,
                warningMessage = warning,
                hasComplexMasksOrClips = hasComplex,
                isAnimated = isAnimated
            )

            SvgLoadResult.Success(
                svg = svg,
                metadata = metadata,
                intrinsicWidth = max(1f, width),
                intrinsicHeight = max(1f, height),
                animatedSvgHtml = animatedHtml
            )
        } catch (e: SVGParseException) {
            SvgLoadResult.Error(SvgLoadError.Malformed(e.message))
        } catch (e: IllegalArgumentException) {
            SvgLoadResult.Error(SvgLoadError.Malformed(e.message))
        } catch (_: OutOfMemoryError) {
            SvgLoadResult.Error(SvgLoadError.FileTooLarge)
        } catch (t: Throwable) {
            SvgLoadResult.Error(SvgLoadError.Unknown(t.message))
        }
    }

    /**
     * Renders an SVG into a centered, letterboxed Bitmap (used for list thumbnails and fallback).
     */
    fun renderThumbnail(
        contentResolver: ContentResolver,
        uri: Uri,
        targetSizePx: Int
    ): Bitmap? {
        return when (val result = loadFromUri(contentResolver, uri)) {
            is SvgLoadResult.Success -> renderToBitmap(result.svg, result.intrinsicWidth, result.intrinsicHeight, targetSizePx, paddingRatio = 0.12f)
            is SvgLoadResult.Error -> null
        }
    }

    fun renderToBitmap(
        svg: SVG,
        intrinsicWidth: Float,
        intrinsicHeight: Float,
        targetSizePx: Int,
        paddingRatio: Float = 0f
    ): Bitmap? {
        val safeSize = targetSizePx.coerceIn(32, 2048)
        return try {
            val bitmap = Bitmap.createBitmap(safeSize, safeSize, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val pad = safeSize * paddingRatio.coerceIn(0f, 0.35f)
            val availW = (safeSize - pad * 2f).coerceAtLeast(1f)
            val availH = (safeSize - pad * 2f).coerceAtLeast(1f)
            val scale = minOf(availW / intrinsicWidth.coerceAtLeast(1f), availH / intrinsicHeight.coerceAtLeast(1f))
            val drawW = intrinsicWidth * scale
            val drawH = intrinsicHeight * scale
            val left = (safeSize - drawW) / 2f
            val top = (safeSize - drawH) / 2f
            svg.renderToCanvas(canvas, RectF(left, top, left + drawW, top + drawH))
            bitmap
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Renders directly onto the provided Android Canvas with letterbox fitting inside [bounds].
     * Preserves crisp vector quality across zoom levels.
     */
    fun renderToCanvasFitted(
        svg: SVG,
        intrinsicWidth: Float,
        intrinsicHeight: Float,
        canvas: Canvas,
        bounds: RectF
    ) {
        val availW = bounds.width().coerceAtLeast(1f)
        val availH = bounds.height().coerceAtLeast(1f)
        val safeW = intrinsicWidth.coerceAtLeast(1f)
        val safeH = intrinsicHeight.coerceAtLeast(1f)
        val scale = minOf(availW / safeW, availH / safeH)
        val drawW = safeW * scale
        val drawH = safeH * scale
        val left = bounds.left + (availW - drawW) / 2f
        val top = bounds.top + (availH - drawH) / 2f
        svg.renderToCanvas(canvas, RectF(left, top, left + drawW, top + drawH))
    }

    /**
     * Reads up to [maxBytes] from [inputStream]. Returns null if the stream exceeds [maxBytes].
     */
    private fun readBoundedBytes(inputStream: InputStream, maxBytes: Long): ByteArray? {
        val buffer = ByteArray(8 * 1024)
        val output = ByteArrayOutputStream()
        var total = 0L
        while (true) {
            val read = inputStream.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) {
                return null
            }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    fun formatNum(value: Float): String {
        return if (abs(value - value.roundToInt()) < 0.01f) {
            value.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun formatAspectRatio(width: Float, height: Float): String {
        if (width <= 0f || height <= 0f) return "—"
        val ratio = width / height
        val roundedW = width.roundToInt()
        val roundedH = height.roundToInt()
        if (roundedW in 1..10000 && roundedH in 1..10000) {
            val g = gcd(roundedW, roundedH)
            val rw = roundedW / g
            val rh = roundedH / g
            if (rw <= 32 && rh <= 32) {
                return "$rw:$rh"
            }
        }
        return String.format(Locale.US, "%.2f:1", ratio)
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0) 1 else x
    }
}
