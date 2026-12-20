package com.svgv.app

import com.svgv.app.data.model.SvgLoadError
import com.svgv.app.data.model.SvgLoadResult
import com.svgv.app.svg.SvgEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SvgEngineTest {

    @Test
    fun `parses valid svg with viewBox shapes gradients and transforms`() {
        val svgXml = """
            <svg xmlns="http://www.w3.org/2000/svg" width="240" height="120" viewBox="0 0 240 120">
              <defs>
                <linearGradient id="g" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" stop-color="#D0F36A"/>
                  <stop offset="100%" stop-color="#1B1B1B"/>
                </linearGradient>
                <clipPath id="clip"><rect x="0" y="0" width="240" height="120"/></clipPath>
              </defs>
              <g clip-path="url(#clip)" transform="translate(10,5)" opacity="0.9">
                <rect x="0" y="0" width="100" height="100" fill="url(#g)"/>
                <circle cx="150" cy="60" r="30" fill="#F2F2F2"/>
                <ellipse cx="200" cy="60" rx="20" ry="12" fill="#A0A0A0"/>
                <line x1="0" y1="0" x2="240" y2="120" stroke="#D0F36A"/>
                <polygon points="10,10 20,30 0,30" fill="#fff"/>
                <polyline points="5,5 15,20 25,5" fill="none" stroke="#fff"/>
                <path d="M10 80 Q 95 10 180 80" stroke="#D0F36A" fill="none"/>
                <text x="12" y="110" fill="#F2F2F2">SVG</text>
              </g>
            </svg>
        """.trimIndent()

        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue("Expected Success, got $result", result is SvgLoadResult.Success)
        val success = result as SvgLoadResult.Success
        assertEquals(240f, success.metadata.displayWidth ?: 0f, 0.01f)
        assertEquals(120f, success.metadata.displayHeight ?: 0f, 0.01f)
        assertEquals("0 0 240 120", success.metadata.viewBoxText)
        assertEquals("2:1", success.metadata.aspectRatioText)
        assertEquals(8, success.metadata.elementCount)
        assertTrue(success.metadata.hasComplexMasksOrClips)
        assertFalse(success.metadata.hasWarnings)
    }

    @Test
    fun `detects unsupported script and animate tags safely`() {
        val svgXml = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
              <script>alert('xss')</script>
              <circle cx="50" cy="50" r="20" fill="#D0F36A">
                <animate attributeName="r" from="10" to="30" dur="1s" repeatCount="indefinite"/>
              </circle>
            </svg>
        """.trimIndent()

        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Success)
        val success = result as SvgLoadResult.Success
        assertTrue(success.metadata.hasWarnings)
        val warning = success.metadata.warningMessage
        assertNotNull(warning)
        assertTrue(warning!!.contains("script"))
        assertTrue(success.metadata.isAnimated)
        val animatedHtml = success.animatedSvgHtml
        assertNotNull(animatedHtml)
        assertFalse("Animated HTML must strip script tags", animatedHtml!!.contains("<script", ignoreCase = true))
        assertTrue("Animated HTML must enforce CSP", animatedHtml.contains("Content-Security-Policy"))
    }

    @Test
    fun `rejects empty byte array`() {
        val result = SvgEngine.parseSvgBytes(ByteArray(0))
        assertTrue(result is SvgLoadResult.Error && result.reason == SvgLoadError.EmptyFile)
    }

    @Test
    fun `rejects malformed xml gracefully`() {
        val badXml = "not an svg file at all"
        val result = SvgEngine.parseSvgBytes(badXml.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Error && result.reason is SvgLoadError.Malformed)
    }

    @Test
    fun `rejects broken svg xml syntax`() {
        val broken = "<svg><path d='M0 0'><unclosed></svg>"
        val result = SvgEngine.parseSvgBytes(broken.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Error && result.reason is SvgLoadError.Malformed)
    }

    @Test
    fun `synthesizes viewBox when only width and height are provided`() {
        val svgXml = """<svg xmlns="http://www.w3.org/2000/svg" width="64" height="64"><circle cx="32" cy="32" r="24"/></svg>"""
        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Success)
        val success = result as SvgLoadResult.Success
        assertEquals(64f, success.intrinsicWidth, 0.01f)
        assertEquals(64f, success.intrinsicHeight, 0.01f)
        assertEquals("1:1", success.metadata.aspectRatioText)
    }

    @Test
    fun `formats aspect ratios accurately`() {
        assertEquals("16:9", SvgEngine.formatAspectRatio(1920f, 1080f))
        assertEquals("1:1", SvgEngine.formatAspectRatio(512f, 512f))
        assertEquals("4:3", SvgEngine.formatAspectRatio(800f, 600f))
    }

    @Test
    fun `sanitizes problematic css without CSSParser errors`() {
        org.robolectric.shadows.ShadowLog.clear()
        val svgXml = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
              <style>
                /* Leading comment */
                @import url("https://example.com/evil.css");
                @keyframes pulse { 0% { opacity: 0; } 100% { opacity: 1; } }
                :root { --accent: #D0F36A; }
                .shape {
                  /* inline comment */
                  --local-var: 4;
                  fill: var(--accent, #ffffff);
                  stroke-width: 2;
                  brokenTokenWithoutColon;
                  *zoom: 1;
                  ;
                }
                @media (prefers-color-scheme: dark) {
                  .ring { stroke: #F2F2F2; }
                }
                @media (prefers-color-scheme: light) {
                  .ring { stroke: #000000; }
                }
              </style>
              <rect class="shape" x="10" y="10" width="80" height="80"
                style="--x:1; badflag; fill: var(--accent, #000); ; stroke: #F2F2F2 !important;" />
              <circle class="ring" cx="50" cy="50" r="20" fill="none" />
            </svg>
        """.trimIndent()

        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue("Expected Success, got $result", result is SvgLoadResult.Success)

        val cssErrors = org.robolectric.shadows.ShadowLog.getLogsForTag("CSSParser")
            .filter { it.type >= android.util.Log.ERROR }
        assertTrue("Expected zero CSSParser errors, got: $cssErrors", cssErrors.isEmpty())
    }

    @Test
    fun `detects css keyframes animation and preserves it safely for playback`() {
        val svgXml = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
              <style>
                @import url("https://evil.example/a.css");
                @keyframes spin { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
                .dot { animation: spin 2s linear infinite; }
              </style>
              <circle class="dot" cx="50" cy="50" r="16" fill="#D0F36A" onload="alert(1)" />
            </svg>
        """.trimIndent()

        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Success)
        val success = result as SvgLoadResult.Success
        assertTrue(success.metadata.isAnimated)
        val html = success.animatedSvgHtml
        assertNotNull(html)
        assertTrue("Must keep @keyframes rule", html!!.contains("@keyframes spin"))
        assertFalse("Must strip @import", html.contains("@import"))
        assertFalse("Must strip inline onload handler", html.contains("onload="))
    }

    @Test
    fun `static svg skips animated html payload`() {
        val svgXml = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><circle cx="12" cy="12" r="8"/></svg>"""
        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Success)
        val success = result as SvgLoadResult.Success
        assertFalse(success.metadata.isAnimated)
        assertEquals(null, success.animatedSvgHtml)
    }

    @Test
    fun `ignores commented out SMIL animation tags`() {
        val svgXml = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
              <!-- <animate attributeName="r" from="10" to="30" dur="1s" /> -->
              <circle cx="50" cy="50" r="20" fill="#D0F36A" />
            </svg>
        """.trimIndent()
        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Success)
        val success = result as SvgLoadResult.Success
        assertFalse("Commented animation must not trigger animated mode", success.metadata.isAnimated)
        assertEquals(null, success.animatedSvgHtml)
    }

    @Test
    fun `strips dangerous data and vbscript hrefs from animated html`() {
        val svgXml = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
              <a href="vbscript:msgbox(1)">
                <image href="data:text/html,&lt;script&gt;alert(1)&lt;/script&gt;" width="50" height="50" />
              </a>
              <circle cx="50" cy="50" r="10" fill="#D0F36A">
                <animate attributeName="r" from="10" to="30" dur="1s" />
              </circle>
            </svg>
        """.trimIndent()
        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Success)
        val html = (result as SvgLoadResult.Success).animatedSvgHtml
        assertNotNull(html)
        assertFalse("Must strip vbscript href", html!!.contains("vbscript:", ignoreCase = true))
        assertFalse("Must strip data:text/ href", html.contains("data:text/", ignoreCase = true))
    }

    @Test
    fun `injects viewBox into animated svg when only width and height exist`() {
        val svgXml = """
            <svg xmlns="http://www.w3.org/2000/svg" width="120" height="60">
              <circle cx="60" cy="30" r="10" fill="#D0F36A">
                <animate attributeName="r" from="10" to="25" dur="1s" />
              </circle>
            </svg>
        """.trimIndent()
        val result = SvgEngine.parseSvgBytes(svgXml.toByteArray(Charsets.UTF_8))
        assertTrue(result is SvgLoadResult.Success)
        val html = (result as SvgLoadResult.Success).animatedSvgHtml
        assertNotNull(html)
        assertTrue("Must inject viewBox from width/height", html!!.contains("viewBox=\"0 0 120 60\""))
    }
}
