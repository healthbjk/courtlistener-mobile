package org.freelawproject.recap.domain.pacer

import org.freelawproject.recap.data.model.UploadType

/**
 * Classifies PACER page types from URL patterns.
 */
object PacerPageDetector {

    fun detectPageType(url: String): UploadType? {
        return when {
            // PDF document link
            url.contains("/doc1/") || url.contains("/docs1/") -> UploadType.PDF
            // Docket report
            url.contains("DktRpt.pl") || url.contains("HistDocQry.pl") -> UploadType.DOCKET
            // Attachment page
            url.contains("doc1") && url.contains("showMultiDocs") -> UploadType.ATTACHMENT_PAGE
            // Docket history report
            url.contains("HistDocQry.pl") -> UploadType.DOCKET_HISTORY_REPORT
            // iQuery page
            url.contains("iquery.pl") -> UploadType.IQUERY_PAGE
            // Claims register
            url.contains("ClaimsAgent") -> UploadType.CLAIMS_REGISTER_PAGE
            // Case query result
            url.contains("CaseQuery") -> UploadType.CASE_QUERY_RESULT_PAGE
            else -> null
        }
    }
}
