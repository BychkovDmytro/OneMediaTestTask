package com.onemediat.test.data.deeplink

import androidx.core.net.toUri
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepLinkValidator @Inject constructor() {

    private val allowedSchemes = setOf("https", "http")

    fun validateUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return try {
            val uri = url.toUri()
            val valid = uri.scheme in allowedSchemes && !uri.host.isNullOrBlank()
            if (valid) url else null
        } catch (e: Exception) {
            null
        }
    }

    fun isExternalUrl(url: String, baseUrl: String): Boolean {
        return try {
            val urlHost = url.toUri().host?.lowercase() ?: return true
            val baseHost = baseUrl.toUri().host?.lowercase() ?: return true
            urlHost != baseHost
        } catch (e: Exception) {
            true
        }
    }
}
