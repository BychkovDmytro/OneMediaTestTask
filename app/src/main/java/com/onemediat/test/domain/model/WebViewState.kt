package com.onemediat.test.domain.model

sealed class WebViewState {
    object Loading : WebViewState()
    data class Success(val title: String) : WebViewState()
    object ContentGate : WebViewState()
    data class Error(val message: String) : WebViewState()
}
