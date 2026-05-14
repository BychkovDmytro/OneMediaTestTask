package com.onemediat.test.ui.webview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.onemediat.test.data.deeplink.DeepLinkValidator
import com.onemediat.test.data.url.UrlObfuscator
import com.onemediat.test.domain.model.WebViewState
import com.onemediat.test.domain.repository.AnalyticsTracker
import com.onemediat.test.domain.repository.ContentGateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class WebViewViewModel @Inject constructor(
    private val contentGateRepository: ContentGateRepository,
    private val analyticsTracker: AnalyticsTracker,
    private val deepLinkValidator: DeepLinkValidator,
    private val urlObfuscator: UrlObfuscator,
) : ViewModel() {

    private val _webViewState = MutableStateFlow<WebViewState>(WebViewState.Loading)
    val webViewState: StateFlow<WebViewState> = _webViewState.asStateFlow()

    val isContentAvailable: StateFlow<Boolean> = contentGateRepository.isContentAvailable
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun resolveUrl(rawUrl: String?): String =
        deepLinkValidator.validateUrl(rawUrl) ?: urlObfuscator.getDefaultUrl()

    fun onNavigateToContent(url: String) {
        analyticsTracker.track("navigate_to_content", url)
    }

    fun onPageStarted() {
        val current = _webViewState.value
        if (current is WebViewState.ContentGate || current is WebViewState.Error) return
        _webViewState.value = WebViewState.Loading
    }

    fun startLoading() {
        _webViewState.value = WebViewState.Loading
    }

    fun onPageFinished(url: String, title: String?) {
        val current = _webViewState.value
        if (current is WebViewState.ContentGate || current is WebViewState.Error) return
        _webViewState.value = WebViewState.Success(title.orEmpty())
        analyticsTracker.track("url_loaded", url)
    }

    fun onPageError(url: String, description: String) {
        if (_webViewState.value is WebViewState.ContentGate) return
        _webViewState.value = WebViewState.Error(description)
        analyticsTracker.track("load_error", url)
    }

    fun onContentGate() {
        _webViewState.value = WebViewState.ContentGate
    }

    fun isExternalUrl(url: String, baseUrl: String): Boolean =
        deepLinkValidator.isExternalUrl(url, baseUrl)
}
