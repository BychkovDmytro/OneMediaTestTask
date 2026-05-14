package com.onemediat.test.ui.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.webkit.WebView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemediat.test.data.url.UrlObfuscator
import com.onemediat.test.domain.model.AnalyticsEvent
import com.onemediat.test.domain.repository.AnalyticsTracker
import com.onemediat.test.domain.repository.ContentGateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val contentGateRepository: ContentGateRepository,
    private val analyticsTracker: AnalyticsTracker,
    private val urlObfuscator: UrlObfuscator,
) : ViewModel() {

    val defaultUrl: String = urlObfuscator.getDefaultUrl()

    val deepLinkSample: String =
        "myapp://game?url=${android.net.Uri.encode("https://news.ycombinator.com")}&title=Hacker%20News"

    val isContentAvailable: StateFlow<Boolean> = contentGateRepository.isContentAvailable
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val analyticsEvents: StateFlow<List<AnalyticsEvent>> = analyticsTracker.events

    private var lastRequestedContent: Boolean? = null

    fun setContentAvailable(available: Boolean) {
        if (lastRequestedContent == available || isContentAvailable.value == available) return
        lastRequestedContent = available
        viewModelScope.launch {
            contentGateRepository.setContentAvailable(available)
        }
    }

    fun sendAnalyticsEvent() {
        analyticsTracker.track("custom_event", "test_send")
    }

    fun clearWebViewCache(context: Context) {
        WebView(context).clearCache(true)
        analyticsTracker.track("cache_cleared")
    }

    fun copyDeepLink(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("deep_link", deepLinkSample))
        analyticsTracker.track("deep_link_copied")
    }

    fun simulateDeepLink(): String {
        analyticsTracker.track("deep_link_simulated")
        return deepLinkSample
    }
}
