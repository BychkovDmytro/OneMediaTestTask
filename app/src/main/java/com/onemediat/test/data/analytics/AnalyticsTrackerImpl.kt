package com.onemediat.test.data.analytics

import android.util.Log
import com.onemediat.test.domain.model.AnalyticsEvent
import com.onemediat.test.domain.repository.AnalyticsTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsTrackerImpl @Inject constructor() : AnalyticsTracker {

    private val _events = MutableStateFlow<List<AnalyticsEvent>>(emptyList())
    override val events: StateFlow<List<AnalyticsEvent>> = _events.asStateFlow()

    private val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    override fun track(name: String, url: String?) {
        val event = AnalyticsEvent(
            timestamp = formatter.format(Date()),
            name = name,
            url = url,
        )
        Log.d("[APP_ANALYTICS]", event.toString())
        _events.update { current -> (listOf(event) + current).take(MAX_EVENTS) }
    }

    companion object {
        private const val MAX_EVENTS = 50
    }
}
