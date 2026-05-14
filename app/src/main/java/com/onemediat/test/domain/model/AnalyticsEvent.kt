package com.onemediat.test.domain.model

data class AnalyticsEvent(
    val timestamp: String,
    val name: String,
    val url: String? = null,
) {
    override fun toString(): String =
        if (url != null) "[$timestamp] $name: $url" else "[$timestamp] $name"
}
