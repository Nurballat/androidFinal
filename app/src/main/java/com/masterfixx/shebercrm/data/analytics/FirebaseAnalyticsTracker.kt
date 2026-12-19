package com.masterfixx.shebercrm.data.analytics


import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.masterfixx.shebercrm.domain.analytics.AnalyticsTracker

class FirebaseAnalyticsTracker(private val analytics: FirebaseAnalytics) : AnalyticsTracker {
    override fun screen(name: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, name)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
        })
    }

    override fun event(name: String, parameterName: String, parameterValue: String) {
        // Do not pass customer names, phone numbers, addresses, or document IDs to Analytics.
        analytics.logEvent(name, Bundle().apply { putString(parameterName, parameterValue) })
    }
}
