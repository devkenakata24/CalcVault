package com.example.apphider

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Accessibility Service that helps with stronger app hiding.
 * - Detects when a hidden app appears in recent apps / app switcher
 * - Can be extended to auto-close or hide UI elements of hidden apps
 */
class HiderAccessibilityService : AccessibilityService() {

    private lateinit var prefs: PrefsHelper

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = PrefsHelper(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // When window state changes (app switcher, recent apps, etc.)
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) {
            val packageName = event.packageName?.toString() ?: return

            // If a hidden app becomes visible in recent apps or launcher, we can react
            if (::prefs.isInitialized && prefs.isHidden(packageName)) {
                // Optional: perform global action to go home or back
                // For privacy, some hiders close the recent apps panel
                // performGlobalAction(GLOBAL_ACTION_HOME)
            }

            // You can also inspect the node tree for app names in recent apps
            // and try to hide specific views (advanced & device-specific)
            val root = rootInActiveWindow ?: return
            // Example: look for text containing hidden app names (very experimental)
            // hideNodesContainingHiddenApps(root)
            root.recycle()
        }
    }

    private fun hideNodesContainingHiddenApps(node: AccessibilityNodeInfo) {
        // Experimental - works only on some launchers / Android versions
        val hidden = prefs.getHiddenPackages()
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val text = child.text?.toString() ?: ""
            val desc = child.contentDescription?.toString() ?: ""

            // If this node shows a hidden app name, try to make it invisible (rarely works)
            // In practice most modern systems protect recent apps UI.
            if (hidden.any { text.contains(it, true) || desc.contains(it, true) }) {
                // child.performAction(...) // limited capabilities
            }
            hideNodesContainingHiddenApps(child)
            child.recycle()
        }
    }

    override fun onInterrupt() {
        // Required override
    }
}
