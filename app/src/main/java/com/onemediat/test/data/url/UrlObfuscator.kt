package com.onemediat.test.data.url

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UrlObfuscator @Inject constructor() {

    private val parts = arrayOf("htt", "ps:/", "/exa", "mpl", "e.co", "m")

    fun getDefaultUrl(): String = parts.joinToString("")
}
