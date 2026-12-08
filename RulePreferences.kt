package com.ridesentry.app

import android.content.Context

data class RuleConfig(
    val minHourlyRate: Double = 30.00,
    val minPerMile: Double = 1.00,
    val includePickupTime: Boolean = true,
    val autoAccept: Boolean = true,
    val autoDecline: Boolean = true,
    val dryRunOnly: Boolean = false,
    val actionDelayMs: Long = 450L,
    val cooldownMs: Long = 3000L
)

object RulePreferences {
    private const val PREFS_NAME = "ridesentry_rules"

    fun load(context: Context): RuleConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return RuleConfig(
            minHourlyRate = prefs.getFloat("min_hourly", 30.00f).toDouble(),
            minPerMile = prefs.getFloat("min_per_mile", 1.00f).toDouble(),
            includePickupTime = prefs.getBoolean("include_pickup", true),
            autoAccept = prefs.getBoolean("auto_accept", true),
            autoDecline = prefs.getBoolean("auto_decline", true),
            dryRunOnly = prefs.getBoolean("dry_run", false),
            actionDelayMs = prefs.getLong("action_delay_ms", 450L),
            cooldownMs = prefs.getLong("cooldown_ms", 3000L)
        )
    }

    fun save(context: Context, config: RuleConfig) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat("min_hourly", config.minHourlyRate.toFloat())
            .putFloat("min_per_mile", config.minPerMile.toFloat())
            .putBoolean("include_pickup", config.includePickupTime)
            .putBoolean("auto_accept", config.autoAccept)
            .putBoolean("auto_decline", config.autoDecline)
            .putBoolean("dry_run", config.dryRunOnly)
            .putLong("action_delay_ms", config.actionDelayMs)
            .putLong("cooldown_ms", config.cooldownMs)
            .apply()
    }
}
