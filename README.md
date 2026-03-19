# RECAP for Android

An Android app that brings [RECAP](https://free.law/recap/) functionality to mobile devices. Browse PACER in an embedded browser, and documents you access are automatically uploaded to the free, public [CourtListener](https://www.courtlistener.com/) archive — just like the [RECAP browser extension](https://chromewebstore.google.com/detail/recap/oiillickanjlaeghobeeknbddaonmjnc) does on desktop.

## What is RECAP?

RECAP ("PACER" spelled backwards) is a project of [Free Law Project](https://free.law/) that turns PACER around. When you use PACER, RECAP automatically contributes the documents you purchase to a free, public archive on CourtListener. This means every document you buy helps others access the same information without paying again.

The browser extension has been doing this on desktop since 2009. This app brings the same capability to Android.

## Features

- **Built-in PACER browser** — Log in and browse PACER directly in the app
- **Automatic PDF upload** — Documents you download are intercepted and uploaded to the RECAP Archive
- **Docket page capture** — Docket and attachment pages are captured and uploaded as well
- **Smart URL bar** — Navigate by URL, CourtListener docket ID, case number, or free-text search
- **Upload history** — Track the status of all your uploads with retry support
- **Debug mode** — Test uploads without modifying the live archive
- **Reliable background uploads** — WorkManager ensures uploads complete even if the app is backgrounded

## Smart URL Bar

The URL bar accepts multiple input formats:

| Input | Action |
|-------|--------|
| `https://ecf.dcd.uscourts.gov/...` | Navigate to URL directly |
| `8903924` | Open CourtListener docket by ID |
| `dcd 1:21-cv-02130` | Search CourtListener by court + case number |
| `dcd pacer:178502` | Open PACER docket report directly |
| `1:21-cv-02130` | Search CourtListener by case number |
| `free speech` | Full-text search on CourtListener |

## Getting Started

### Prerequisites

- Android Studio (latest stable)
- Android device or emulator running Android 8.0+ (API 26)
- A [CourtListener account](https://www.courtlistener.com/) and API token
- A PACER account (for browsing PACER)

### Building

1. Clone the repo:
   ```
   git clone https://github.com/healthbjk/courtlistener-mobile.git
   ```
2. Open in Android Studio
3. Let Gradle sync and download dependencies
4. Build and run on your device or emulator

### Setup

1. Open the app and go to the **Settings** tab
2. Enter your CourtListener API token (get one at [courtlistener.com/help/api/rest/](https://www.courtlistener.com/help/api/rest/))
3. Tap **Test Connection** to verify
4. Enable **Debug mode** for initial testing (uploads won't modify the live archive)
5. Switch to the **Browse** tab and log in to PACER

## Architecture

Kotlin + Jetpack Compose, following MVVM with these layers:

- **UI** — Compose screens with WebView (Browser, History, Settings)
- **Domain** — PACER URL parsing, court ID mapping, document ID normalization
- **Data** — Room database (upload history), Retrofit (CourtListener API), DataStore (settings)
- **Worker** — WorkManager for reliable background uploads

### How It Works

1. You browse PACER in the embedded WebView
2. `PacerWebViewClient` detects PACER pages and extracts metadata (court, case ID) from URLs
3. `PacerDownloadListener` intercepts PDF downloads
4. The PDF is downloaded using OkHttp with PACER session cookies bridged from the WebView
5. An upload record is created in the Room database
6. `UploadWorker` sends the document to CourtListener via multipart POST to `/api/rest/v4/recap/`
7. The upload status is tracked and displayed in the History tab

### PACER Document ID Normalization

PACER document IDs contain a 4th digit that is a UI flag (0 = attachment page, 1 = direct download). This must be normalized to `0` before uploading, matching the behavior of the Chrome extension.

## API Access

This app uses the [RECAP Upload API](https://www.courtlistener.com/help/api/rest/recap/#recap-upload) (`/api/rest/v4/recap/`). This API is used by the RECAP browser extension and may require authorization from Free Law Project. [Contact them](https://www.courtlistener.com/contact/) if you need access.

## Contributing

Contributions are welcome! Some areas that could use work:

- **ACMS support** — Appellate courts using the new ACMS system have different URL patterns
- **Docket HTML upload** — Improving the page type detection and HTML capture
- **Share intent** — Accept PDFs shared from other apps (e.g., Chrome downloads)
- **Notifications** — Show upload progress notifications
- **Testing** — More unit tests and integration tests

## License

This project is licensed under the GNU General Public License v3.0 — see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- [Free Law Project](https://free.law/) for building and maintaining CourtListener and the RECAP ecosystem
- The [RECAP browser extension](https://github.com/freelawproject/recap-chrome) whose logic this app replicates
