package com.onemediat.test.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onOpenWebView: (url: String, title: String, fromDeepLink: Boolean) -> Unit,
    onOpenPolicy: () -> Unit,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val isContentAvailable by viewModel.isContentAvailable.collectAsStateWithLifecycle()
    val events by viewModel.analyticsEvents.collectAsStateWithLifecycle()

    var urlInput by remember { mutableStateOf(viewModel.defaultUrl) }
    var menuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Secure WebView Demo") },
                actions = {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Open Policy") },
                                onClick = {
                                    menuExpanded = false
                                    onOpenPolicy()
                                },
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
        ) {
            item {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Enter URL to load") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            item {
                Button(
                    onClick = { onOpenWebView(urlInput.trim(), "", false) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = urlInput.isNotBlank(),
                ) {
                    Text("Open Secure WebView")
                }
            }

            item {
                OutlinedButton(
                    onClick = { viewModel.clearWebViewCache(context) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Clear WebView Cache")
                }
            }

            item { HorizontalDivider() }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Content available", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = isContentAvailable,
                        onCheckedChange = { viewModel.setContentAvailable(it) },
                    )
                }
            }

            item { HorizontalDivider() }

            item {
                Text(
                    "Analytics",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            item {
                OutlinedButton(
                    onClick = { viewModel.sendAnalyticsEvent() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Send Analytics Event")
                }
            }

            if (events.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            events.forEach { event ->
                                Text(
                                    text = event.toString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
            }

            item { HorizontalDivider() }

            item {
                Text(
                    "Deep Link",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "For deep link test",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SelectionContainer(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = viewModel.deepLinkSample,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { viewModel.copyDeepLink(context) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                                }
                            },
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        val deepLink = viewModel.simulateDeepLink()
                        val uri = deepLink.toUri()
                        val url = uri.getQueryParameter("url") ?: viewModel.defaultUrl
                        val title = uri.getQueryParameter("title") ?: ""
                        onOpenWebView(url, title, true)
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Simulate Deep Link")
                }
            }
        }
    }
}
