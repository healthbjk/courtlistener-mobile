package org.freelawproject.recap.domain.pacer

/**
 * Maps PACER court subdomains to CourtListener court IDs.
 * Most pass through directly; a few require special mapping.
 */
object CourtIdMapper {

    private val SPECIAL_MAPPINGS = mapOf(
        "azb" to "arb",
        "cofc" to "uscfc",
        "neb" to "nebraskab",
        "nysb-mega" to "nysb"
    )

    fun convert(pacerCourt: String): String {
        return SPECIAL_MAPPINGS[pacerCourt] ?: pacerCourt
    }
}
