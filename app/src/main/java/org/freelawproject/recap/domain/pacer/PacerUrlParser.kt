package org.freelawproject.recap.domain.pacer

/**
 * Parses PACER URLs to detect PACER sites and extract metadata.
 * Replicates the Chrome extension's URL detection logic.
 */
object PacerUrlParser {

    // Matches CM/ECF and PACER sites: ecf.XXX.uscourts.gov or pacer.XXX.uscourts.gov
    private val PACER_SITE_REGEX =
        Regex("""^\w+://(ecf|pacer)\.(\w+)(?:\.audio)?\.uscourts\.gov""")

    // Matches ACMS (Appellate Case Management System) sites
    private val ACMS_SITE_REGEX =
        Regex("""^\w+://(\w+)-showdoc\.azurewebsites\.us""")

    // Extracts pacer_doc_id from /doc1/XXXXX or /docs1/XXXXX URLs
    private val DOC_ID_REGEX =
        Regex("""/docs?1/(\d+)""")

    // Extracts pacer_case_id from URL parameters
    private val CASE_ID_REGEX =
        Regex("""[?&]caseid=(\d+)""", RegexOption.IGNORE_CASE)

    // Extracts document number from docket entry links
    private val DOC_NUM_REGEX =
        Regex("""[?&]de_seq_num=(\d+)""", RegexOption.IGNORE_CASE)

    data class PacerMetadata(
        val isPacerSite: Boolean,
        val court: String? = null,
        val pacerDocId: String? = null,
        val pacerCaseId: String? = null,
        val documentNumber: String? = null,
        val isAcms: Boolean = false
    )

    fun parse(url: String): PacerMetadata {
        // Check standard PACER/CM-ECF sites
        val pacerMatch = PACER_SITE_REGEX.find(url)
        if (pacerMatch != null) {
            val rawCourt = pacerMatch.groupValues[2]
            val court = CourtIdMapper.convert(rawCourt)
            return extractDocumentMetadata(url, court, isAcms = false)
        }

        // Check ACMS sites
        val acmsMatch = ACMS_SITE_REGEX.find(url)
        if (acmsMatch != null) {
            val rawCourt = acmsMatch.groupValues[1]
            val court = CourtIdMapper.convert(rawCourt)
            return extractDocumentMetadata(url, court, isAcms = true)
        }

        return PacerMetadata(isPacerSite = false)
    }

    private fun extractDocumentMetadata(url: String, court: String, isAcms: Boolean): PacerMetadata {
        val docIdMatch = DOC_ID_REGEX.find(url)
        val rawDocId = docIdMatch?.groupValues?.get(1)
        val normalizedDocId = if (rawDocId != null && !isAcms) {
            PacerDocIdNormalizer.normalize(rawDocId)
        } else {
            rawDocId
        }

        val caseIdMatch = CASE_ID_REGEX.find(url)
        val caseId = caseIdMatch?.groupValues?.get(1)

        val docNumMatch = DOC_NUM_REGEX.find(url)
        val docNum = docNumMatch?.groupValues?.get(1)

        return PacerMetadata(
            isPacerSite = true,
            court = court,
            pacerDocId = normalizedDocId,
            pacerCaseId = caseId,
            documentNumber = docNum,
            isAcms = isAcms
        )
    }

    fun isPacerUrl(url: String): Boolean {
        return PACER_SITE_REGEX.containsMatchIn(url) || ACMS_SITE_REGEX.containsMatchIn(url)
    }
}
