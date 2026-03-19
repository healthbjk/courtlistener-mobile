package org.freelawproject.recap.ui.browser

import android.webkit.CookieManager
import android.webkit.DownloadListener
import org.freelawproject.recap.domain.pacer.PacerDocIdNormalizer
import org.freelawproject.recap.domain.pacer.PacerUrlParser

class PacerDownloadListener(
    private val onPdfDownload: (url: String, cookies: String?, pacerDocId: String?, documentNumber: String?) -> Unit
) : DownloadListener {

    override fun onDownloadStart(
        url: String?,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?,
        contentLength: Long
    ) {
        url ?: return

        // Only intercept PDF downloads
        val isPdf = mimeType?.contains("pdf", ignoreCase = true) == true
                || url.contains("/doc1/", ignoreCase = true)
                || url.contains("/docs1/", ignoreCase = true)
                || contentDisposition?.contains(".pdf", ignoreCase = true) == true

        if (!isPdf) return

        // Extract metadata from the download URL
        val metadata = PacerUrlParser.parse(url)
        val pacerDocId = metadata.pacerDocId

        // Get cookies from the WebView's cookie manager for the download
        val cookies = CookieManager.getInstance().getCookie(url)

        onPdfDownload(url, cookies, pacerDocId, metadata.documentNumber)
    }
}
