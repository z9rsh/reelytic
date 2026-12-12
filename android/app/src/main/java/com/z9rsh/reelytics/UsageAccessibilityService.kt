package com.z9rsh.reelytics

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class UsageAccessibilityService : AccessibilityService() {
    private var currentTrackedPackage: String? = null
    private var sessionStart = 0L
    private val tracked = setOf("com.instagram.android", "com.google.android.youtube")

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val nextPackage = event.packageName?.toString()
        if (nextPackage == currentTrackedPackage) return
        finishSession(System.currentTimeMillis())
        if (nextPackage in tracked) {
            currentTrackedPackage = nextPackage
            sessionStart = System.currentTimeMillis()
        }
    }

    override fun onInterrupt() { finishSession(System.currentTimeMillis()) }

    override fun onDestroy() {
        finishSession(System.currentTimeMillis())
        super.onDestroy()
    }

    private fun finishSession(end: Long) {
        val pkg = currentTrackedPackage ?: return
        val start = sessionStart
        currentTrackedPackage = null
        sessionStart = 0L
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val seconds = ((end - start) / 1000L).coerceAtLeast(0L)
        if (seconds < 1L) return
        val appName = if (pkg == "com.instagram.android") "instagram" else "youtube"
        val data = hashMapOf(
            "app" to appName,
            "packageName" to pkg,
            "startedAt" to start,
            "endedAt" to end,
            "durationSeconds" to seconds,
            "eventType" to "app_session",
            "createdAt" to FieldValue.serverTimestamp()
        )
        FirebaseFirestore.getInstance().collection("users").document(user.uid)
            .collection("sessions").document(UUID.randomUUID().toString()).set(data)
    }
}
