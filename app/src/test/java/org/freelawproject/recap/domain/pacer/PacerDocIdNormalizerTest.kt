package org.freelawproject.recap.domain.pacer

import org.junit.Assert.assertEquals
import org.junit.Test

class PacerDocIdNormalizerTest {

    @Test
    fun `normalizes fourth digit from 1 to 0`() {
        assertEquals("035021404350", PacerDocIdNormalizer.normalize("035121404350"))
    }

    @Test
    fun `leaves already-normalized ID unchanged`() {
        assertEquals("035021404350", PacerDocIdNormalizer.normalize("035021404350"))
    }

    @Test
    fun `handles short IDs gracefully`() {
        assertEquals("abc", PacerDocIdNormalizer.normalize("abc"))
    }

    @Test
    fun `handles various court codes`() {
        // Court code 017 (Southern District of Florida)
        assertEquals("01702427473", PacerDocIdNormalizer.normalize("01712427473"))
    }
}
