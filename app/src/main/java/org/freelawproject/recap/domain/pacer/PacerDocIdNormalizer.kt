package org.freelawproject.recap.domain.pacer

/**
 * Normalizes PACER document IDs by setting the 4th digit to zero.
 *
 * The 4th digit is a UI flag: 0 = show attachment page, 1 = direct download.
 * For uploads to CourtListener, this must always be 0.
 *
 * Example: "035121404350" → "035021404350"
 */
object PacerDocIdNormalizer {

    fun normalize(pacerDocId: String): String {
        if (pacerDocId.length < 4) return pacerDocId
        return pacerDocId.substring(0, 3) + "0" + pacerDocId.substring(4)
    }
}
