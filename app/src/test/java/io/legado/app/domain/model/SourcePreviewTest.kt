package io.legado.app.domain.model

import org.junit.Assert.*
import org.junit.Test

class SourcePreviewTest {
    @Test fun `preview warns about short or suspicious content without rejecting the source`() {
        val preview = sampleSourceContent("<p>请先登录后阅读</p>")
        assertTrue(preview.shortContent)
        assertTrue(preview.suspiciousContent)
        assertFalse(preview.excerpt.contains("<p>"))
        assertNull(preview.failure)
    }

    @Test fun `long content keeps a bounded excerpt and full character count`() {
        val preview = sampleSourceContent("正文".repeat(1000))
        assertEquals(2000, preview.characterCount)
        assertEquals(700, preview.excerpt.length)
        assertFalse(preview.shortContent)
        assertFalse(preview.suspiciousContent)
    }
}
