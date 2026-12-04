# Utube Basic — independent experimental build

Independent test build from the existing AdShield PRO Mobile code. This branch has its own Android application ID (`com.adshield.utubebasic`), so it can be installed alongside the existing BASIC and PRO apps. This is an independent app, not an official YouTube or Google product.

- Opens the actual mobile YouTube website directly after local filtering initialization; no custom launcher or browser toolbar.
- One GeckoView/session, no custom app shortcuts, tabs, VPN, proxy or background service.
- Media suspension when hidden; release the browser session after 30 seconds in background or on memory pressure while hidden. On return, reload the last YouTube URL if released. Playback time and scroll position may be lost.
- Top-level navigation is limited to HTTPS YouTube/youtu.be URLs. Google account sign-in requests offer a user-confirmed handoff to YouTube in an external browser. External browser login does not transfer to Utube Basic; in-app authenticated YouTube is not supported. No experimental credential-capture or embedded OAuth bypass is implemented. Utube Basic filters do not apply outside the app. No account credentials, cookies or OAuth tokens are copied.
- Keep the previously working GeckoView version and all network rules and scriptlet files. Content-script injection is restricted to YouTube.
- Foreground RAM, battery, CPU and blocking performance require real-device comparison; no quantified improvement is claimed.

Build: Android SDK 37.2, AGP 9.4.0, Gradle 9.6.0, JDK 17. Android 8.0+ (API 26). Separate ARMv7, ARM64 and universal debug artifacts. For private testing only.

Test on Wi-Fi first: compare startup, ads, playback, fullscreen, returning after 30 seconds and memory use against PRO at the same video resolution. Data package accounting is not guaranteed.

## License
Independent test build, not affiliated with uBlock Origin or Mozilla. Original notices copied into upstream-notices. GPL-3.0-or-later applies to reused uBO Lite code and this project; GeckoView MPL-2.0. Upstream source and build scripts/filter sources must be obtained for complete corresponding source before redistribution; this project does not establish full corresponding-source compliance. Original source release: https://github.com/uBlockOrigin/uBOL-home/releases/tag/2026.1127.1828 ; filter source: https://github.com/uBlockOrigin/uAssets . GeckoView: https://mozilla.github.io/geckoview/ .

## Experimental branding update

Uses a distinct red circular play icon, white startup screen and the actual mobile YouTube website, with no additional native dashboard. Existing one-session memory controls, GeckoView and filtering assets are unchanged. No RAM, startup or login performance claim has been measured. Google account use is an external-browser handoff only. Private test build, not ready for public redistribution until applicable source and license obligations are met.
