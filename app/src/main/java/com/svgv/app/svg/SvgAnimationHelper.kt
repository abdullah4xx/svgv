package com.svgv.app.svg

/**
 * Detects SMIL and CSS animations inside SVG files and builds a hardened,
 * offline-only HTML wrapper for playing them in a JS-disabled WebView.
 */
object SvgAnimationHelper {

    private val smilTagRegex = Regex(
        "<(animate|animateTransform|animateMotion|animateColor|set)\\b",
        RegexOption.IGNORE_CASE
    )
    private val cssKeyframesRegex = Regex("@(-webkit-)?keyframes\\b", RegexOption.IGNORE_CASE)
    private val cssAnimationPropRegex = Regex(
        "\\banimation(-name|-duration)?\\s*:",
        RegexOption.IGNORE_CASE
    )

    private val scriptBlockRegex = Regex(
        "<script\\b[^>]*>.*?</script\\s*>|<script\\b[^>]*/\\s*>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val foreignObjectRegex = Regex(
        "<foreignObject\\b[^>]*>.*?</foreignObject\\s*>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val inlineEventAttrRegex = Regex(
        "\\s+on[a-zA-Z]+\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+)",
        RegexOption.IGNORE_CASE
    )
    private val xmlCommentRegex = Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL)
    private val externalHrefAttrRegex = Regex(
        "\\s+(?:xlink:)?href\\s*=\\s*([\"'])(?:https?:|ftp:|file:|javascript:|vbscript:|data:text/|//)[^\"']*\\1",
        RegexOption.IGNORE_CASE
    )
    private val cssImportRegex = Regex(
        "@import\\b[^;]*;",
        RegexOption.IGNORE_CASE
    )
    private val externalCssUrlRegex = Regex(
        "url\\(\\s*['\"]?(?:https?:|ftp:|file:|javascript:|data:text/|//)[^)'\"]*['\"]?\\s*\\)",
        RegexOption.IGNORE_CASE
    )
    private val xmlDeclRegex = Regex(
        "<\\?xml[^>]*\\?>",
        RegexOption.IGNORE_CASE
    )
    private val docTypeRegex = Regex(
        "<!DOCTYPE[^>]*>",
        RegexOption.IGNORE_CASE
    )
    private val styleBlockRegex = Regex(
        "(<style\\b[^>]*>)(.*?)(</style\\s*>)",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val mediaLightRegex = Regex(
        "@media\\s*\\([^)]*prefers-color-scheme\\s*:\\s*light[^)]*\\)\\s*\\{",
        RegexOption.IGNORE_CASE
    )
    private val mediaDarkRegex = Regex(
        "@media\\s*\\([^)]*prefers-color-scheme\\s*:\\s*dark[^)]*\\)\\s*\\{",
        RegexOption.IGNORE_CASE
    )
    private val svgOpenTagRegex = Regex(
        "<svg\\b([^>]*)>",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val widthAttrRegex = Regex("\\bwidth\\s*=\\s*[\"']\\s*([0-9.]+)(?:px)?\\s*[\"']", RegexOption.IGNORE_CASE)
    private val heightAttrRegex = Regex("\\bheight\\s*=\\s*[\"']\\s*([0-9.]+)(?:px)?\\s*[\"']", RegexOption.IGNORE_CASE)

    fun isAnimated(rawSvg: String): Boolean {
        val stripped = if (rawSvg.contains("<!--")) xmlCommentRegex.replace(rawSvg, "") else rawSvg
        if (smilTagRegex.containsMatchIn(stripped)) return true
        if (cssKeyframesRegex.containsMatchIn(stripped)) return true
        if (cssAnimationPropRegex.containsMatchIn(stripped)) {
            // Confirm it lives inside a <style> tag or style= attribute to avoid false positives in text
            val hasStyle = stripped.contains("<style", ignoreCase = true) ||
                stripped.contains("style=", ignoreCase = true)
            if (hasStyle) return true
        }
        return false
    }

    /**
     * Produces a strict offline HTML document containing the sanitized animated SVG.
     * Preserves SMIL animations and CSS `@keyframes` / `animation` rules while removing
     * scripts, inline event handlers, foreignObject elements, and external URLs.
     */
    fun buildSafeAnimatedHtml(rawSvg: String): String {
        var sanitized = rawSvg
        sanitized = xmlDeclRegex.replace(sanitized, "")
        sanitized = docTypeRegex.replace(sanitized, "")
        sanitized = scriptBlockRegex.replace(sanitized, "")
        sanitized = foreignObjectRegex.replace(sanitized, "")
        sanitized = inlineEventAttrRegex.replace(sanitized, "")
        sanitized = externalHrefAttrRegex.replace(sanitized, "")

        // Sanitize <style> blocks while keeping @keyframes & animations intact
        sanitized = styleBlockRegex.replace(sanitized) { match ->
            val open = match.groupValues[1]
            var css = match.groupValues[2]
            val close = match.groupValues[3]
            css = cssImportRegex.replace(css, "")
            css = externalCssUrlRegex.replace(css, "none")
            css = dropMediaBlocks(css, mediaLightRegex)
            css = unwrapMediaBlocks(css, mediaDarkRegex)
            "$open$css$close"
        }

        // Remove any external url(...) inside inline styles
        sanitized = externalCssUrlRegex.replace(sanitized, "none")

        // Ensure the <svg> root fills the centered frame cleanly while preserving aspect ratio
        sanitized = ensureResponsiveSvgAttributes(sanitized)

        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no" />
              <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'; img-src data:;" />
              <style>
                html, body {
                  margin: 0;
                  padding: 0;
                  width: 100%;
                  height: 100%;
                  background: transparent;
                  overflow: hidden;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                }
                body > svg {
                  width: 100%;
                  height: 100%;
                  max-width: 100%;
                  max-height: 100%;
                  display: block;
                }
              </style>
            </head>
            <body>$sanitized</body>
            </html>
        """.trimIndent()
    }

    private fun ensureResponsiveSvgAttributes(svg: String): String {
        val match = svgOpenTagRegex.find(svg) ?: return svg
        var attrs = match.groupValues[1]
        if (!attrs.contains("viewBox", ignoreCase = true)) {
            val w = widthAttrRegex.find(attrs)?.groupValues?.get(1)?.toFloatOrNull()
            val h = heightAttrRegex.find(attrs)?.groupValues?.get(1)?.toFloatOrNull()
            if (w != null && h != null && w > 0f && h > 0f) {
                attrs = "$attrs viewBox=\"0 0 ${SvgEngine.formatNum(w)} ${SvgEngine.formatNum(h)}\""
            }
        }
        if (!attrs.contains("preserveAspectRatio", ignoreCase = true)) {
            attrs = "$attrs preserveAspectRatio=\"xMidYMid meet\""
        }
        return svg.replaceRange(match.range, "<svg$attrs>")
    }

    private fun dropMediaBlocks(css: String, headerRegex: Regex): String {
        var result = css
        var match = headerRegex.find(result)
        while (match != null) {
            val openBrace = match.range.last
            val closeBrace = findMatchingBrace(result, openBrace)
            result = result.removeRange(match.range.first, (closeBrace + 1).coerceAtMost(result.length))
            match = headerRegex.find(result)
        }
        return result
    }

    private fun unwrapMediaBlocks(css: String, headerRegex: Regex): String {
        var result = css
        var match = headerRegex.find(result)
        while (match != null) {
            val openBrace = match.range.last
            val closeBrace = findMatchingBrace(result, openBrace)
            val inner = if (closeBrace > openBrace && closeBrace < result.length) {
                result.substring(openBrace + 1, closeBrace)
            } else {
                ""
            }
            result = result.replaceRange(
                match.range.first,
                (closeBrace + 1).coerceAtMost(result.length),
                inner
            )
            match = headerRegex.find(result)
        }
        return result
    }

    private fun findMatchingBrace(text: String, openIndex: Int): Int {
        var depth = 0
        for (i in openIndex until text.length) {
            when (text[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
        }
        return (text.length - 1).coerceAtLeast(openIndex)
    }
}
