package com.ridesentry.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class RideAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastOfferFingerprint: String? = null
    private var lastActionTimestampMs: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkgName = event.packageName?.toString() ?: return
        if (pkgName != "com.ubercab.driver") return

        val root = rootInActiveWindow ?: return
        val nodes = collectNodes(root)
        val texts = nodes.mapNotNull { node ->
            node.text?.toString()?.takeIf { it.isNotBlank() }
                ?: node.contentDescription?.toString()?.takeIf { it.isNotBlank() }
        }

        // Only evaluate when an Accept affordance is actually present on screen
        val acceptNode = findAcceptNode(nodes) ?: return
        val parsed = OfferParser.parse(texts) ?: return

        val rules = RulePreferences.load(this)
        val now = System.currentTimeMillis()
        if (parsed.fingerprint == lastOfferFingerprint &&
            (now - lastActionTimestampMs) < rules.cooldownMs
        ) {
            return
        }

        val evaluation = OfferDecisionEngine.evaluate(parsed, rules)
        lastOfferFingerprint = parsed.fingerprint
        lastActionTimestampMs = now

        OfferLogStore.append(
            this,
            "$%.2f / %d min = $%.2f/hr -> %s".format(
                parsed.fareUsd,
                evaluation.totalMinutes,
                evaluation.hourlyRate,
                evaluation.decision.name
            )
        )

        when (evaluation.decision) {
            OfferDecision.ACCEPT -> scheduleClick(acceptNode, rules.actionDelayMs)
            OfferDecision.DECLINE -> {
                val declineNode = findDeclineNode(nodes)
                if (declineNode != null) {
                    scheduleClick(declineNode, rules.actionDelayMs)
                }
            }
            OfferDecision.OBSERVE -> Unit
        }
    }

    override fun onInterrupt() {
        handler.removeCallbacksAndMessages(null)
    }

    private fun collectNodes(root: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val result = ArrayList<AccessibilityNodeInfo>(64)
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            result.add(node)
            for (i in 0 until node.childCount) {
                walk(node.getChild(i))
            }
        }
        walk(root)
        return result
    }

    private fun findAcceptNode(nodes: List<AccessibilityNodeInfo>): AccessibilityNodeInfo? {
        return nodes.firstOrNull { node ->
            val label = node.text?.toString()?.trim()?.lowercase().orEmpty()
            val desc = node.contentDescription?.toString()?.trim()?.lowercase().orEmpty()
            (label == "accept" || label == "tap to accept" || desc == "accept") &&
                (node.isClickable || node.parent?.isClickable == true)
        }
    }

    private fun findDeclineNode(nodes: List<AccessibilityNodeInfo>): AccessibilityNodeInfo? {
        return nodes.firstOrNull { node ->
            val label = node.text?.toString()?.trim()?.lowercase().orEmpty()
            val desc = node.contentDescription?.toString()?.trim()?.lowercase().orEmpty()
            val viewId = node.viewIdResourceName?.lowercase().orEmpty()
            (label == "decline" || desc == "decline" || desc == "close" ||
                desc == "dismiss" || viewId.contains("dismiss") || viewId.contains("decline")) &&
                (node.isClickable || node.parent?.isClickable == true)
        }
    }

    private fun scheduleClick(target: AccessibilityNodeInfo, delayMs: Long) {
        handler.postDelayed({
            val clicked = target.performAction(AccessibilityNodeInfo.ACTION_CLICK) ||
                (target.parent?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true)

            if (!clicked) {
                val rect = Rect()
                target.getBoundsInScreen(rect)
                if (!rect.isEmpty) {
                    dispatchTap(rect.exactCenterX(), rect.exactCenterY())
                }
            }
        }, delayMs)
    }

    private fun dispatchTap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, 60L))
            .build()
        dispatchGesture(gesture, null, null)
    }
}
