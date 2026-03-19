package org.freelawproject.recap.domain.pacer

import org.junit.Assert.assertEquals
import org.junit.Test

class CourtIdMapperTest {

    @Test
    fun `maps azb to arb`() {
        assertEquals("arb", CourtIdMapper.convert("azb"))
    }

    @Test
    fun `maps cofc to uscfc`() {
        assertEquals("uscfc", CourtIdMapper.convert("cofc"))
    }

    @Test
    fun `maps neb to nebraskab`() {
        assertEquals("nebraskab", CourtIdMapper.convert("neb"))
    }

    @Test
    fun `maps nysb-mega to nysb`() {
        assertEquals("nysb", CourtIdMapper.convert("nysb-mega"))
    }

    @Test
    fun `passes through standard court codes`() {
        assertEquals("dcd", CourtIdMapper.convert("dcd"))
        assertEquals("cafc", CourtIdMapper.convert("cafc"))
        assertEquals("nyed", CourtIdMapper.convert("nyed"))
    }
}
