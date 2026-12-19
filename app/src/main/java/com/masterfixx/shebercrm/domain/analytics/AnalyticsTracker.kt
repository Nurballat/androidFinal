package com.masterfixx.shebercrm.domain.analytics

/** Product analytics. Never pass customer names, phones, addresses or document ids. */
interface AnalyticsTracker {
    fun screen(name: String)
    fun event(name: String, parameterName: String, parameterValue: String)
}
