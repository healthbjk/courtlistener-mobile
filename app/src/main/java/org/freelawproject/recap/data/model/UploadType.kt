package org.freelawproject.recap.data.model

enum class UploadType(val value: Int) {
    DOCKET(1),
    PDF(2),
    ATTACHMENT_PAGE(3),
    DOCKET_HISTORY_REPORT(4),
    APPELLATE_DOCKET(5),
    APPELLATE_ATTACHMENT_PAGE(6),
    IQUERY_PAGE(7),
    CASE_QUERY_RESULT_PAGE(8),
    APPELLATE_CASE_QUERY_PAGE(9),
    CLAIMS_REGISTER_PAGE(10),
    ZIP(11),
    ACMS_DOCKET_JSON(12),
    ACMS_ATTACHMENT_PAGE(13);

    companion object {
        fun fromValue(value: Int): UploadType? = entries.find { it.value == value }
    }
}
