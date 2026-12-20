package com.svgv.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SvgFormatters {

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "Unknown size"
        val kb = bytes / 1024.0
        if (kb < 1.0) return "$bytes B"
        val mb = kb / 1024.0
        if (mb < 1.0) return String.format(Locale.US, "%.1f KB", kb)
        return String.format(Locale.US, "%.2f MB", mb)
    }

    fun formatDate(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return "—"
        val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        return formatter.format(Date(timestampMillis))
    }

    fun formatDimensions(width: Float?, height: Float?): String {
        if (width == null || height == null || width <= 0f || height <= 0f) return "Not specified"
        val wStr = if (width % 1f == 0f) width.toInt().toString() else String.format(Locale.US, "%.1f", width)
        val hStr = if (height % 1f == 0f) height.toInt().toString() else String.format(Locale.US, "%.1f", height)
        return "$wStr × $hStr px"
    }

    fun stripSvgExtension(fileName: String): String {
        return fileName.removeSuffix(".svg").removeSuffix(".SVG")
    }
}
