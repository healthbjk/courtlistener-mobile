# RECAP for Android

> ## ⚠️ Use Firefox for Android + the official RECAP add-on
>
> **If you want to use RECAP on an Android phone today, install [Firefox for Android](https://play.google.com/store/apps/details?id=org.mozilla.firefox) and add the official [RECAP add-on](https://addons.mozilla.org/en-US/android/addon/recap-195534/).** That is the real, supported, working path — it is published and maintained by [Free Law Project](https://free.law/) itself, and it does everything this app was trying to do (browse PACER, capture documents, upload them to the RECAP Archive).
>
> **The standalone native app in this repository does not work for uploads and has been deprecated.** See [Why this app was deprecated](#why-this-app-was-deprecated) below. The source is kept for reference only.

## Use RECAP on Android (the working way)

1. Install **[Firefox for Android](https://play.google.com/store/apps/details?id=org.mozilla.firefox)** from the Play Store.
2. Open **[the RECAP add-on page](https://addons.mozilla.org/en-US/android/addon/recap-195534/)** in Firefox and tap **Add to Firefox**.
   - Firefox for Android has supported open extensions since December 2023, so this works on a normal, up-to-date Firefox.
3. Browse to [PACER](https://pacer.uscourts.gov/) in Firefox and log in as usual.
4. That's it. Every document you purchase is automatically contributed to the free, public [RECAP Archive](https://www.courtlistener.com/recap/) on CourtListener, and documents others have already contributed become available to you for free right inside PACER — exactly like the desktop extension.

No separate app, no API token to configure, no server. It is the same extension Free Law Project ships on desktop, running on your phone.

## What is RECAP?

RECAP ("PACER" spelled backwards) is a project of [Free Law Project](https://free.law/) that turns PACER around. When you use PACER, RECAP automatically contributes the documents you purchase to a free, public archive on CourtListener. This means every document you buy helps others access the same information without paying again. The browser extension has been doing this on desktop since 2009.

## Why this app was deprecated

This repository began as an attempt to build a *native* Android app that replicated the RECAP extension: browse PACER in an embedded WebView, intercept document downloads, and upload them to CourtListener. That approach cannot work as a standalone app, for a reason that is fundamental rather than a bug:

**The RECAP upload API is not public.** The endpoint the app posts to (`/api/rest/v4/recap/`) is, [in Free Law Project's own words](https://www.courtlistener.com/help/api/rest/recap/), *"used by the RECAP extension and a handful of special partners… This API is not available to the public."* A normal CourtListener API token authenticates *who you are*, but the upload endpoint checks a server-side allowlist that ordinary accounts are not on, so every upload is rejected.

The official extension works because it ships with a **single privileged token, baked into the extension**, tied to an account Free Law Project has authorized for uploads — not the individual user's token. A standalone third-party app has no legitimate way to obtain that authorization, so its uploads fail no matter how correct the rest of the code is.

Because Firefox for Android can run the genuine, already-authorized RECAP extension directly, a native re-implementation is also **unnecessary**: the sanctioned path already exists on mobile. Rather than ship something that silently fails or misappropriates Free Law Project's credentials, this project recommends the Firefox add-on instead.

### If you want a native mobile client anyway

The only legitimate way to build a standalone mobile RECAP client that uploads is to **coordinate with [Free Law Project](https://www.courtlistener.com/contact/)** and arrange an authorized upload path, the way the extension has one. If you pursue that, the code here (PACER URL parsing, court-ID mapping, document-ID normalization, the upload pipeline) may be a useful starting point — but note it has known issues documented in the project history and should not be treated as production-ready.

## About the archived code

The `app/` directory contains the original experimental implementation, kept for reference. It is **not** a working product. Highlights of what it contains:

- **UI** — Jetpack Compose screens with an embedded WebView (Browser, History, Settings)
- **Domain** — PACER URL parsing, court ID mapping, document ID normalization (ported from the Chrome extension's logic)
- **Data** — Room database, Retrofit client, DataStore settings
- **Worker** — WorkManager background upload jobs

Beyond the fundamental upload-authorization problem above, the code has known defects (for example, network calls on the main thread and a request-logging interceptor left enabled in release builds). It is not maintained.

## Acknowledgments

- [Free Law Project](https://free.law/) for building and maintaining CourtListener, the RECAP Archive, and the official RECAP extensions for Chrome, Firefox, and Safari — including the [Firefox for Android add-on](https://addons.mozilla.org/en-US/android/addon/recap-195534/) that this project now recommends.
- The [RECAP browser extension](https://github.com/freelawproject/recap-chrome) whose logic this app studied and replicated.

## License

This project is licensed under the GNU General Public License v3.0 — see the [LICENSE](LICENSE) file for details.
