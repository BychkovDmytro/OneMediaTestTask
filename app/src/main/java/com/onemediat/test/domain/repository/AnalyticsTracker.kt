package com.onemediat.test.domain.repository

import com.onemediat.test.domain.model.AnalyticsEvent
import kotlinx.coroutines.flow.StateFlow

interface AnalyticsTracker {
    val events: StateFlow<List<AnalyticsEvent>>
    fun track(name: String, url: String? = null)
}
