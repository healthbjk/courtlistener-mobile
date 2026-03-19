package org.freelawproject.recap.domain.pacer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PacerUrlParserTest {

    @Test
    fun `detects standard CM-ECF site`() {
        val result = PacerUrlParser.parse("https://ecf.dcd.uscourts.gov/cgi-bin/DktRpt.pl?178502")
        assertTrue(result.isPacerSite)
        assertEquals("dcd", result.court)
    }

    @Test
    fun `detects PACER subdomain site`() {
        val result = PacerUrlParser.parse("https://pacer.cafc.uscourts.gov/")
        assertTrue(result.isPacerSite)
        assertEquals("cafc", result.court)
    }

    @Test
    fun `extracts pacer_doc_id from doc1 URL`() {
        val result = PacerUrlParser.parse("https://ecf.flp.uscourts.gov/doc1/035021404350")
        assertTrue(result.isPacerSite)
        assertEquals("035021404350", result.pacerDocId)
    }

    @Test
    fun `normalizes pacer_doc_id fourth digit to zero`() {
        val result = PacerUrlParser.parse("https://ecf.flp.uscourts.gov/doc1/035121404350")
        assertEquals("035021404350", result.pacerDocId)
    }

    @Test
    fun `extracts pacer_case_id from URL params`() {
        val result = PacerUrlParser.parse("https://ecf.dcd.uscourts.gov/cgi-bin/DktRpt.pl?caseid=12345")
        assertEquals("12345", result.pacerCaseId)
    }

    @Test
    fun `maps special court codes`() {
        val azb = PacerUrlParser.parse("https://ecf.azb.uscourts.gov/")
        assertEquals("arb", azb.court)

        val cofc = PacerUrlParser.parse("https://ecf.cofc.uscourts.gov/")
        assertEquals("uscfc", cofc.court)

        val neb = PacerUrlParser.parse("https://ecf.neb.uscourts.gov/")
        assertEquals("nebraskab", neb.court)
    }

    @Test
    fun `non-PACER site returns false`() {
        val result = PacerUrlParser.parse("https://www.google.com/search?q=pacer")
        assertFalse(result.isPacerSite)
        assertNull(result.court)
    }

    @Test
    fun `isPacerUrl helper works`() {
        assertTrue(PacerUrlParser.isPacerUrl("https://ecf.dcd.uscourts.gov/"))
        assertFalse(PacerUrlParser.isPacerUrl("https://www.example.com/"))
    }

    @Test
    fun `handles audio subdomain`() {
        val result = PacerUrlParser.parse("https://ecf.ca9.audio.uscourts.gov/")
        assertTrue(result.isPacerSite)
        assertEquals("ca9", result.court)
    }
}
