package com.ridesentry.app

data class ParsedOffer(
    val fareUsd: Double,
    val pickupMinutes: Int,
    val tripMinutes: Int,
    val totalMiles: Double,
    val fingerprint: String
)

object OfferParser {
    private val fareRegex = Regex("""\$\s*(\d+(?:\.\d{1,2})?)""")
    private val pickupRegex = Regex("""(\d+)\s*min(?:s|utes?)?\s*(?:\(([\d.]+)\s*mi\))?\s*away""", RegexOption.IGNORE_CASE)
    private val durationRegex = Regex("""(\d+)\s*min(?:s|utes?)?\s*(?:\(([\d.]+)\s*mi\))?""", RegexOption.IGNORE_CASE)
    private val milesRegex = Regex("""([\d.]+)\s*mi(?:les?)?""", RegexOption.IGNORE_CASE)

    fun parse(nodeTexts: List<String>): ParsedOffer? {
        if (nodeTexts.isEmpty()) return null

        val joined = nodeTexts.joinToString(" | ")
        val fare = fareRegex.find(joined)?.groupValues?.get(1)?.toDoubleOrNull() ?: return null

        var pickupMinutes = 0
        var tripMinutes = 0
        var totalMiles = 0.0

        val pickupMatch = pickupRegex.find(joined)
        if (pickupMatch != null) {
            pickupMinutes = pickupMatch.groupValues[1].toIntOrNull() ?: 0
            totalMiles += pickupMatch.groupValues[2].toDoubleOrNull() ?: 0.0
        }

        // Collect all remaining duration matches not already counted as pickup
        val allDurations = durationRegex.findAll(joined).toList()
        for (match in allDurations) {
            val mins = match.groupValues[1].toIntOrNull() ?: continue
            val miles = match.groupValues[2].toDoubleOrNull() ?: 0.0
            if (pickupMatch != null && match.range.first == pickupMatch.range.first) {
                continue
            }
            if (tripMinutes == 0) {
                tripMinutes = mins
                totalMiles += miles
                break
            }
        }

        // Fallback if only one duration appeared or hours format was not used
        if (tripMinutes == 0 && pickupMinutes > 0 && allDurations.size == 1) {
            tripMinutes = pickupMinutes
            pickupMinutes = 0
        }

        if (tripMinutes == 0) return null

        if (totalMiles <= 0.0) {
            totalMiles = milesRegex.findAll(joined)
                .mapNotNull { it.groupValues[1].toDoubleOrNull() }
                .sum()
        }

        val fingerprint = "%.2f|%d|%d|%.1f".format(fare, pickupMinutes, tripMinutes, totalMiles)
        return ParsedOffer(
            fareUsd = fare,
            pickupMinutes = pickupMinutes,
            tripMinutes = tripMinutes,
            totalMiles = totalMiles,
            fingerprint = fingerprint
        )
    }
}
