package com.onemediat.test

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.browser.customtabs.CustomTabsIntent
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.onemediat.test.data.deeplink.DeepLinkValidator
import com.onemediat.test.data.url.UrlObfuscator
import com.onemediat.test.domain.repository.AnalyticsTracker
import com.onemediat.test.navigation.AppNavigation
import com.onemediat.test.navigation.buildWebViewRoute
import com.onemediat.test.ui.theme.OneMediaTestTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.core.net.toUri

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var analyticsTracker: AnalyticsTracker
    @Inject lateinit var deepLinkValidator: DeepLinkValidator
    @Inject lateinit var urlObfuscator: UrlObfuscator

    private lateinit var navController: NavHostController
    private var customTabLaunched = false

    private val policyUrl = "https://tiger.oneappssite.website/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            navController = rememberNavController()
            OneMediaTestTheme {
                AppNavigation(
                    navController = navController,
                    onOpenPolicy = ::openPolicyInCustomTab,
                )
            }
        }
        handleDeepLinkIntent(intent, coldStart = true)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent, coldStart = false)
    }

    override fun onResume() {
        super.onResume()
        if (customTabLaunched) {
            customTabLaunched = false
            analyticsTracker.track("custom_tab_closed_app_finished")
            finishAndRemoveTask()
            android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    private fun handleDeepLinkIntent(intent: Intent, coldStart: Boolean) {
        val data = intent.data ?: return

        when {
            data.scheme == "myapp" && data.host == "game" -> {
                val rawUrl = data.getQueryParameter("url")
                val title = data.getQueryParameter("title") ?: ""
                val validUrl = deepLinkValidator.validateUrl(rawUrl) ?: urlObfuscator.getDefaultUrl()
                navigateToWebView(validUrl, title, fromDeepLink = true, coldStart = coldStart)
            }

            data.scheme == "fdsqwoxss" && data.host == "menu" -> {
                customTabLaunched = false
                analyticsTracker.track("deep_link_to_game_triggered")
                navigateToWebView(
                    url = urlObfuscator.getDefaultUrl(),
                    title = "",
                    fromDeepLink = true,
                    coldStart = coldStart,
                )
            }
        }
    }

    private fun navigateToWebView(url: String, title: String, fromDeepLink: Boolean, coldStart: Boolean) {
        val route = buildWebViewRoute(url, title, fromDeepLink)
        if (coldStart) {
            window.decorView.post { navController.navigate(route) }
        } else {
            navController.navigate(route)
        }
    }

    private fun openPolicyInCustomTab() {
        analyticsTracker.track("custom_tab_opened")
        customTabLaunched = true
        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
            .launchUrl(this, policyUrl.toUri())
    }
}
