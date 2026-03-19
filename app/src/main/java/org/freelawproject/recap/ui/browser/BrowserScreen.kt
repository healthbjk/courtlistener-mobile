package org.freelawproject.recap.ui.browser

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay

@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var webView by remember { mutableStateOf<WebView?>(null) }
    val focusManager = LocalFocusManager.current

    // Track URL bar text separately so user can edit it
    var urlBarValue by remember { mutableStateOf(TextFieldValue(uiState.currentUrl)) }
    var isUrlBarFocused by remember { mutableStateOf(false) }

    // Sync URL bar with page navigation (only when not focused/editing)
    LaunchedEffect(uiState.currentUrl) {
        if (!isUrlBarFocused) {
            urlBarValue = TextFieldValue(uiState.currentUrl)
        }
    }

    // Handle navigation requests from ViewModel
    LaunchedEffect(uiState.navigationRequest) {
        uiState.navigationRequest?.let { url ->
            webView?.loadUrl(url)
            viewModel.clearNavigationRequest()
        }
    }

    // Auto-dismiss snackbar
    LaunchedEffect(uiState.lastUploadMessage) {
        if (uiState.lastUploadMessage != null) {
            delay(4000)
            viewModel.clearMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // URL bar + nav controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { webView?.goBack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { webView?.goForward() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, "Forward",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            OutlinedTextField(
                value = urlBarValue,
                onValueChange = { urlBarValue = it },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .onFocusChanged { focusState ->
                        isUrlBarFocused = focusState.isFocused
                        if (focusState.isFocused) {
                            // Select all text when focused
                            urlBarValue = urlBarValue.copy(
                                selection = TextRange(0, urlBarValue.text.length)
                            )
                        }
                    },
                textStyle = MaterialTheme.typography.bodySmall,
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent
                ),
                placeholder = {
                    Text(
                        "URL, docket ID, case number, or search",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = if (uiState.isOnPacerSite && !isUrlBarFocused) {
                    {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CAF50))
                        )
                    }
                } else {
                    null
                },
                trailingIcon = {
                    if (isUrlBarFocused && urlBarValue.text.isNotEmpty()) {
                        IconButton(onClick = {
                            urlBarValue = TextFieldValue("")
                        }) {
                            Icon(Icons.Default.Clear, "Clear",
                                modifier = Modifier.size(18.dp))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(
                    onGo = {
                        viewModel.navigateTo(urlBarValue.text)
                        focusManager.clearFocus()
                    }
                )
            )

            IconButton(onClick = { webView?.reload() }) {
                Icon(Icons.Default.Refresh, "Reload",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // RECAP active banner
        AnimatedVisibility(
            visible = uiState.isOnPacerSite,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF4CAF50).copy(alpha = 0.1f))
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "RECAP active — documents will be uploaded to CourtListener",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF4CAF50)
                )
            }
        }

        // WebView
        Box(modifier = Modifier.weight(1f)) {
            PacerWebView(
                onWebViewCreated = { webView = it },
                onUrlChanged = viewModel::onUrlChanged,
                onPdfDownload = viewModel::onPdfDownloadIntercepted,
                onDocketPageLoaded = viewModel::onDocketPageLoaded
            )

            // Upload status snackbar
            if (uiState.lastUploadMessage != null) {
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.clearMessage() }) {
                            Text("Dismiss")
                        }
                    }
                ) {
                    Text(uiState.lastUploadMessage!!)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PacerWebView(
    onWebViewCreated: (WebView) -> Unit,
    onUrlChanged: (String) -> Unit,
    onPdfDownload: (url: String, cookies: String?, pacerDocId: String?, documentNumber: String?) -> Unit,
    onDocketPageLoaded: (html: String, url: String, uploadType: org.freelawproject.recap.data.model.UploadType) -> Unit
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    builtInZoomControls = true
                    displayZoomControls = false
                    setSupportMultipleWindows(false)
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    userAgentString = settings.userAgentString.replace(
                        "wv",
                        "RECAP-Android/1.0"
                    )
                }

                // Enable cookies for PACER session management
                CookieManager.getInstance().setAcceptCookie(true)
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

                webViewClient = PacerWebViewClient(
                    onUrlChanged = onUrlChanged,
                    onDocketPageLoaded = onDocketPageLoaded
                )

                setDownloadListener(PacerDownloadListener(onPdfDownload))

                loadUrl("https://pacer.uscourts.gov")
                onWebViewCreated(this)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
