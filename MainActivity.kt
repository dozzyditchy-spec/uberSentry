package com.ridesentry.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ridesentry.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val current = RulePreferences.load(this)
        binding.minHourlyInput.setText("%.2f".format(current.minHourlyRate))
        binding.minPerMileInput.setText("%.2f".format(current.minPerMile))
        binding.includePickupSwitch.isChecked = current.includePickupTime
        binding.autoAcceptSwitch.isChecked = current.autoAccept
        binding.autoDeclineSwitch.isChecked = current.autoDecline
        binding.dryRunSwitch.isChecked = current.dryRunOnly

        binding.openAccessibilityBtn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        binding.saveRulesBtn.setOnClickListener {
            val minHourly = binding.minHourlyInput.text.toString().toDoubleOrNull() ?: 30.0
            val minPerMile = binding.minPerMileInput.text.toString().toDoubleOrNull() ?: 0.0
            val updated = RuleConfig(
                minHourlyRate = minHourly,
                minPerMile = minPerMile,
                includePickupTime = binding.includePickupSwitch.isChecked,
                autoAccept = binding.autoAcceptSwitch.isChecked,
                autoDecline = binding.autoDeclineSwitch.isChecked,
                dryRunOnly = binding.dryRunSwitch.isChecked
            )
            RulePreferences.save(this, updated)
            Toast.makeText(this, "Rules saved ($%.2f/hr)".format(minHourly), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        val enabled = isAccessibilityServiceEnabled()
        binding.serviceStatusText.text = if (enabled) {
            "Accessibility Service: Active"
        } else {
            "Accessibility Service: Disabled (Tap below to enable)"
        }
        val logs = OfferLogStore.getAll(this)
        binding.recentLogsText.text = if (logs.isEmpty()) {
            "No offers evaluated yet."
        } else {
            logs.joinToString("\n")
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expected = "$packageName/${RideAccessibilityService::class.java.name}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabledServices)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expected, ignoreCase = true)) {
                return true
            }
        }
        return false
    }
}
