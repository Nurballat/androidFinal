package com.masterfixx.shebercrm.data.analytics

interface AnalyticsTracker {
    fun screen(name: String)
    fun event(name: String, parameterName: String, parameterValue: String)
}
