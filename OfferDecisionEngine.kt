package com.ridesentry.app

enum class OfferDecision {
    ACCEPT,
    DECLINE,
    OBSERVE
}

data class EvaluationResult(
    val hourlyRate: Double,
    val perMileRate: Double,
    val totalMinutes: Int,
    val decision: OfferDecision,
    val reason: String
)

object OfferDecisionEngine {
    fun evaluate(offer: ParsedOffer, rules: RuleConfig): EvaluationResult {
        val totalMinutes = if (rules.includePickupTime) {
            (offer.pickupMinutes + offer.tripMinutes).coerceAtLeast(1)
        } else {
            offer.tripMinutes.coerceAtLeast(1)
        }

        val hourlyRate = (offer.fareUsd / totalMinutes.toDouble()) * 60.0
        val perMileRate = if (offer.totalMiles > 0.0) offer.fareUsd / offer.totalMiles else 0.0

        val meetsHourly = hourlyRate >= rules.minHourlyRate
        val meetsPerMile = rules.minPerMile <= 0.0 || perMileRate >= rules.minPerMile
        val qualifies = meetsHourly && meetsPerMile

        if (rules.dryRunOnly) {
            return EvaluationResult(
                hourlyRate = hourlyRate,
                perMileRate = perMileRate,
                totalMinutes = totalMinutes,
                decision = OfferDecision.OBSERVE,
                reason = "Dry-run: $%.2f/hr (%d min)".format(hourlyRate, totalMinutes)
            )
        }

        return if (qualifies) {
            if (rules.autoAccept) {
                EvaluationResult(
                    hourlyRate = hourlyRate,
                    perMileRate = perMileRate,
                    totalMinutes = totalMinutes,
                    decision = OfferDecision.ACCEPT,
                    reason = "Accept: $%.2f/hr >= $%.2f/hr".format(hourlyRate, rules.minHourlyRate)
                )
            } else {
                EvaluationResult(
                    hourlyRate = hourlyRate,
                    perMileRate = perMileRate,
                    totalMinutes = totalMinutes,
                    decision = OfferDecision.OBSERVE,
                    reason = "Qualifies ($%.2f/hr), auto-accept off".format(hourlyRate)
                )
            }
        } else {
            if (rules.autoDecline) {
                EvaluationResult(
                    hourlyRate = hourlyRate,
                    perMileRate = perMileRate,
                    totalMinutes = totalMinutes,
                    decision = OfferDecision.DECLINE,
                    reason = "Decline: $%.2f/hr < $%.2f/hr".format(hourlyRate, rules.minHourlyRate)
                )
            } else {
                EvaluationResult(
                    hourlyRate = hourlyRate,
                    perMileRate = perMileRate,
                    totalMinutes = totalMinutes,
                    decision = OfferDecision.OBSERVE,
                    reason = "Low rate ($%.2f/hr), auto-decline off".format(hourlyRate)
                )
            }
        }
    }
}
