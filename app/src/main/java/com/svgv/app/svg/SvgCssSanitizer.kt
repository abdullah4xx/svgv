package com.svgv.app.svg

/**
 * Sanitizes SVG CSS (`<style>` blocks and inline `style="..."` attributes) so
 * AndroidSVG 1.4's strict CSSParser does not terminate early with
 * `E/CSSParser: CSS parser terminated early due to error: Expected ':'`.
 *
 * Also performs lightweight resolution of CSS custom properties (`--var` / `var(--var, fallback)`)
 * so modern SVGs from Figma/Illustrator/Lucide keep their intended colors.
 */
object SvgCssSanitizer {

    private val styleBlockRegex = Regex(
        "(<style\\b[^>]*>)(.*?)(</style\\s*>)",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val inlineStyleAttrRegex = Regex(
        "(\\bstyle\\s*=\\s*)(\"([^\"]*)\"|'([^']*)')",
        RegexOption.IGNORE_CASE
    )
    private val cssCommentRegex = Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL)
    private val htmlCommentTokenRegex = Regex("<!--|-->")
    private val validPropNameRegex = Regex("^[a-zA-Z][a-zA-Z0-9-]*$")
    private val customPropDeclRegex = Regex("(^|[;{]\\s*)(--[a-zA-Z0-9_-]+)\\s*:\\s*([^;{}]+)")
    private val varFuncRegex = Regex("var\\(\\s*(--[a-zA-Z0-9_-]+)(?:\\s*,\\s*([^()]+))?\\s*\\)")

    // Match CSS properties inside SVG tags when resolving var() references
    private val cdataPrefix = "<![CDATA["
    private val cdataSuffix = "]]>"

    fun sanitize(rawSvg: String): String {
        val hasStyleTag = rawSvg.contains("<style", ignoreCase = true)
        val hasInlineStyle = rawSvg.contains("style=", ignoreCase = true)
        if (!hasStyleTag && !hasInlineStyle) {
            return rawSvg
        }

        // First collect any simple CSS custom properties defined in <style> blocks
        val cssVars = mutableMapOf<String, String>()
        if (hasStyleTag) {
            styleBlockRegex.findAll(rawSvg).forEach { match ->
                val rawBody = unwrapCdata(match.groupValues[2]).first
                val cleaned = cssCommentRegex.replace(rawBody, "")
                customPropDeclRegex.findAll(cleaned).forEach { varMatch ->
                    val name = varMatch.groupValues[2].trim()
                    val value = varMatch.groupValues[3].trim()
                    if (name.isNotEmpty() && value.isNotEmpty() && !value.contains("var(")) {
                        cssVars[name] = value
                    }
                }
            }
        }

        var result = rawSvg

        // Sanitize <style> blocks
        if (hasStyleTag) {
            result = styleBlockRegex.replace(result) { match ->
                val openTag = match.groupValues[1]
                val body = match.groupValues[2]
                val closeTag = match.groupValues[3]

                val (innerCss, hadCdata) = unwrapCdata(body)
                val sanitizedCss = sanitizeStylesheet(innerCss, cssVars)
                if (sanitizedCss.isBlank()) {
                    ""
                } else {
                    val wrapped = if (hadCdata) {
                        "$cdataPrefix$sanitizedCss$cdataSuffix"
                    } else {
                        sanitizedCss
                    }
                    "$openTag$wrapped$closeTag"
                }
            }
        }

        // Sanitize inline style="..." attributes
        if (hasInlineStyle) {
            result = inlineStyleAttrRegex.replace(result) { match ->
                val prefix = match.groupValues[1]
                val quoted = match.groupValues[2]
                val quoteChar = if (quoted.startsWith("'")) '\'' else '"'
                val rawDecls = if (quoteChar == '"') match.groupValues[3] else match.groupValues[4]

                val sanitizedDecls = sanitizeDeclarations(rawDecls, cssVars)
                if (sanitizedDecls.isBlank()) {
                    ""
                } else {
                    "$prefix$quoteChar$sanitizedDecls$quoteChar"
                }
            }
        }

        // Resolve any remaining var(--foo, fallback) inside presentation attributes
        if (result.contains("var(")) {
            result = resolveVarCalls(result, cssVars)
        }

        return result
    }

    private fun unwrapCdata(body: String): Pair<String, Boolean> {
        val trimmed = body.trim()
        return if (trimmed.startsWith(cdataPrefix, ignoreCase = true) && trimmed.endsWith(cdataSuffix)) {
            val start = trimmed.indexOf('[', startIndex = 3) + 1
            val end = trimmed.length - cdataSuffix.length
            trimmed.substring(start, end) to true
        } else {
            body to false
        }
    }

    internal fun sanitizeStylesheet(css: String, cssVars: Map<String, String>): String {
        val noComments = htmlCommentTokenRegex.replace(cssCommentRegex.replace(css, ""), "")
        val out = StringBuilder()
        var i = 0
        val n = noComments.length

        while (i < n) {
            // Skip whitespace and stray semicolons
            while (i < n && (noComments[i].isWhitespace() || noComments[i] == ';')) {
                i++
            }
            if (i >= n) break

            // Handle @-rules (@keyframes, @media, @font-face, @import, @charset, @supports, @layer, etc.)
            if (noComments[i] == '@') {
                val headerStart = i
                while (i < n && noComments[i] != '{' && noComments[i] != ';') {
                    i++
                }
                if (i >= n) break

                if (noComments[i] == ';') {
                    // Drop semicolon-terminated at-rules (@import, @charset, @namespace)
                    i++
                    continue
                }

                // Brace-balanced at-rule block
                val header = noComments.substring(headerStart, i).trim()
                val blockEnd = findMatchingBrace(noComments, i)
                val inner = noComments.substring(i + 1, blockEnd)
                i = blockEnd + 1

                val lowerHeader = header.lowercase()
                when {
                    lowerHeader.startsWith("@media") -> {
                        val query = header.removePrefix("@media").removePrefix("@MEDIA").trim().lowercase()
                        when {
                            query.contains("prefers-color-scheme") && query.contains("dark") -> {
                                // Permanent dark mode: unwrap dark-mode rules directly
                                val unwrapped = sanitizeStylesheet(inner, cssVars)
                                if (unwrapped.isNotBlank()) out.append(unwrapped).append('\n')
                            }
                            query == "all" || query == "screen" -> {
                                val sanitizedInner = sanitizeStylesheet(inner, cssVars)
                                if (sanitizedInner.isNotBlank()) {
                                    out.append(header).append(" {").append(sanitizedInner).append("}\n")
                                }
                            }
                            else -> {
                                // Skip unsupported media queries (e.g. light mode, min-width, print)
                            }
                        }
                    }
                    else -> {
                        // Drop @keyframes, @font-face, @supports, @layer, @property, etc.
                    }
                }
                continue
            }

            // Regular CSS rule: selector { declarations }
            val selectorStart = i
            while (i < n && noComments[i] != '{' && noComments[i] != '}') {
                i++
            }
            if (i >= n) break

            if (noComments[i] == '}') {
                // Stray closing brace — skip it
                i++
                continue
            }

            val selector = noComments.substring(selectorStart, i).trim()
            val blockEnd = findMatchingBrace(noComments, i)
            val body = noComments.substring(i + 1, blockEnd)
            i = blockEnd + 1

            if (selector.isBlank()) continue
            // Drop :root variable-only selectors and nested CSS blocks inside declarations
            if (selector.equals(":root", ignoreCase = true)) continue

            val flatBody = stripNestedBlocks(body)
            val cleanedDecls = sanitizeDeclarations(flatBody, cssVars)
            if (cleanedDecls.isBlank()) continue

            out.append(selector).append(" {").append(cleanedDecls).append("}\n")
        }

        return out.toString().trim()
    }

    internal fun sanitizeDeclarations(raw: String, cssVars: Map<String, String>): String {
        val noComments = cssCommentRegex.replace(raw, "")
        val parts = splitDeclarations(noComments)
        val valid = mutableListOf<String>()

        for (part in parts) {
            val trimmed = part.trim()
            if (trimmed.isEmpty()) continue

            val colonIdx = trimmed.indexOf(':')
            if (colonIdx <= 0) {
                // Missing ':' or empty property name — would trigger AndroidSVG CSSParser error
                continue
            }

            val prop = trimmed.substring(0, colonIdx).trim()
            if (prop.startsWith("--") || !validPropNameRegex.matches(prop)) {
                // Custom properties (--foo) and non-standard tokens (*zoom, _fill, etc.) fail in AndroidSVG 1.4
                continue
            }

            var value = trimmed.substring(colonIdx + 1).trim()
            if (value.isEmpty()) continue

            // Unwrap CSS !important cleanly (AndroidSVG 1.4 occasionally trips on spacing around !important)
            value = value.replace(Regex("\\s*!\\s*important\\s*$", RegexOption.IGNORE_CASE), "").trim()
            if (value.isEmpty()) continue

            if (value.contains("var(")) {
                value = resolveVarCalls(value, cssVars)
                // If an unresolved var() remains, drop the declaration so parser stays clean
                if (value.contains("var(")) continue
            }

            // Skip CSS functions AndroidSVG 1.4 cannot parse
            val lowerValue = value.lowercase()
            if (lowerValue.startsWith("calc(") || lowerValue.startsWith("clamp(") ||
                lowerValue.startsWith("min(") || lowerValue.startsWith("max(") ||
                lowerValue.startsWith("env(")
            ) {
                continue
            }

            // Block external url(...) references other than internal #id fragments
            if (lowerValue.contains("url(") && !lowerValue.contains("url(#") &&
                !lowerValue.contains("url('#") && !lowerValue.contains("url(\"#")
            ) {
                continue
            }

            valid.add("$prop:$value")
        }

        return valid.joinToString(";")
    }

    private fun resolveVarCalls(input: String, cssVars: Map<String, String>): String {
        var current = input
        var passes = 0
        while (current.contains("var(") && passes < 4) {
            val next = varFuncRegex.replace(current) { match ->
                val varName = match.groupValues[1].trim()
                val fallback = match.groupValues[2].trim()
                val resolved = cssVars[varName]
                when {
                    !resolved.isNullOrBlank() -> resolved
                    fallback.isNotEmpty() -> fallback
                    else -> match.value
                }
            }
            if (next == current) break
            current = next
            passes++
        }
        return current
    }

    private fun splitDeclarations(raw: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var parenDepth = 0
        var quote: Char? = null

        for (ch in raw) {
            when {
                quote != null -> {
                    current.append(ch)
                    if (ch == quote) quote = null
                }
                ch == '\'' || ch == '"' -> {
                    quote = ch
                    current.append(ch)
                }
                ch == '(' -> {
                    parenDepth++
                    current.append(ch)
                }
                ch == ')' -> {
                    if (parenDepth > 0) parenDepth--
                    current.append(ch)
                }
                ch == ';' && parenDepth == 0 -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) {
            result.add(current.toString())
        }
        return result
    }

    private fun stripNestedBlocks(body: String): String {
        if (!body.contains('{')) return body
        val out = StringBuilder()
        var depth = 0
        for (ch in body) {
            when (ch) {
                '{' -> depth++
                '}' -> if (depth > 0) depth--
                else -> if (depth == 0) out.append(ch)
            }
        }
        return out.toString()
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
        return text.length
    }
}
