package org.freelawproject.recap.ui.browser

import android.graphics.Bitmap
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import org.freelawproject.recap.data.model.UploadType
import org.freelawproject.recap.domain.pacer.PacerPageDetector
import org.freelawproject.recap.domain.pacer.PacerUrlParser

class PacerWebViewClient(
    private val onUrlChanged: (String) -> Unit,
    private val onDocketPageLoaded: (html: String, url: String, uploadType: UploadType) -> Unit
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val url = request?.url?.toString() ?: return false
        onUrlChanged(url)
        // Allow all navigation to proceed within the WebView
        return false
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        url?.let { onUrlChanged(it) }
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        url ?: return
        view ?: return

        val metadata = PacerUrlParser.parse(url)
        if (!metadata.isPacerSite) return

        // Detect page type and capture HTML for docket/attachment pages
        val pageType = PacerPageDetector.detectPageType(url)
        if (pageType == UploadType.DOCKET || pageType == UploadType.ATTACHMENT_PAGE) {
            view.evaluateJavascript(
                "(function() { return document.documentElement.outerHTML; })()"
            ) { html ->
                if (html != null && html != "null" && html.length > 100) {
                    // JavaScript returns escaped string, unescape it
                    val unescaped = html
                        .removePrefix("\"")
                        .removeSuffix("\"")
                        .replace("\\\"", "\"")
                        .replace("\\n", "\n")
                        .replace("\\t", "\t")
                        .replace("\\\\", "\\")
                    onDocketPageLoaded(unescaped, url, pageType)
                }
            }
        }

        // Inject JavaScript to extract additional metadata from the page
        // This extracts document numbers from docket entry links
        view.evaluateJavascript("""
            (function() {
                var caseIdInput = document.querySelector('input[name="caseid"]');
                if (caseIdInput) return JSON.stringify({caseid: caseIdInput.value});
                return null;
            })()
        """.trimIndent()) { /* Additional metadata extraction if needed */ }
    }
}
