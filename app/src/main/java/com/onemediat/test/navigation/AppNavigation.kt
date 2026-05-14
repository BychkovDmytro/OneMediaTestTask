package com.onemediat.test.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.onemediat.test.ui.main.MainScreen
import com.onemediat.test.ui.webview.WebViewScreen

const val ROUTE_MAIN = "main"
const val ROUTE_WEBVIEW = "webview"

fun buildWebViewRoute(url: String, title: String = "", fromDeepLink: Boolean = false): String {
    val encodedUrl = android.net.Uri.encode(url)
    val encodedTitle = android.net.Uri.encode(title)
    return "$ROUTE_WEBVIEW?url=$encodedUrl&title=$encodedTitle&fromDeepLink=$fromDeepLink"
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    onOpenPolicy: () -> Unit,
) {
    NavHost(navController = navController, startDestination = ROUTE_MAIN) {

        composable(ROUTE_MAIN) {
            MainScreen(
                onOpenWebView = { url, title, fromDeepLink ->
                    navController.navigate(buildWebViewRoute(url, title, fromDeepLink))
                },
                onOpenPolicy = onOpenPolicy,
            )
        }

        composable(
            route = "$ROUTE_WEBVIEW?url={url}&title={title}&fromDeepLink={fromDeepLink}",
            arguments = listOf(
                navArgument("url") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("title") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("fromDeepLink") {
                    type = NavType.BoolType
                    defaultValue = false
                },
            ),
        ) { backStackEntry ->
            val url = backStackEntry.arguments?.getString("url")
            val title = backStackEntry.arguments?.getString("title") ?: ""
            val fromDeepLink = backStackEntry.arguments?.getBoolean("fromDeepLink") ?: false
            WebViewScreen(
                initialUrl = url,
                initialTitle = title,
                fromDeepLink = fromDeepLink,
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
