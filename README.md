# AdShield PRO Mobile 1.0 beta — developer project

**Not a compiled APK.** No Android SDK/Gradle or dependency download was available in the creation environment. Build and real-device behavior remain unverified.

## Build
- Use JDK 17, Gradle 9.6.0, Android Gradle Plugin 9.4.0, Android SDK platform 37.2 and an Internet connection. Open this root in Android Studio; use installed Gradle 9.6.0 if prompted (there is no wrapper jar). Sync and Build > Generate App Bundles or APKs > Generate APKs, or use `gradle :app:assembleDebug` / `BUILD_APK.bat` on Windows with Gradle in PATH.
- Low-spec PC alternative: use a private GitHub repository with these project files (including `.github`); Actions > Build Android debug APK > Run workflow. Download the artifact after the build succeeds. GitHub usage limits apply. Do not distribute publicly before license compliance.
- Output: `app/build/outputs/apk/debug/`. Choose arm64-v8a for most modern phones, armeabi-v7a for 32-bit Android, or universal when unsure. APK size depends on GeckoView; not a tiny browser. Debug APK is for private testing only.
- Install APK on your phone from a trusted transfer; allow installation from that source only if needed. Android 8.0+ required (API 26); actual device compatibility unverified.

## Test
1. Start on Wi-Fi. Wait for filter extension installed status. If initialization fails, retry; if still failing, capture Android Studio Logcat. The status confirms extension installation, not actual blocking.
2. Open YouTube and play at least ten videos. Check pre-roll and mid-roll ads and startup delays. Test Facebook, Instagram and TikTok, then add/remove a custom HTTPS web app. Confirm normal navigation and fullscreen.
3. Test package accounting separately: record provider balances before/after a small video test on mobile data, with Wi-Fi off. A direct connection is not a guarantee that traffic is covered by a package.

## Architecture and limits
- Native Android Java launcher; GeckoView browser; no VPN service, proxy, root, package scanning, or external app control. Only web versions, not official native apps. No app-created remote telemetry or backend. Websites/GeckoView may communicate normally. HTTPS only, external schemes denied; sign-in/new-window flows may not work.
- Adapted from the supplied AdShield PRO V2.5 Edge build. 18,689 static block/allow rules from seven selected lists, filtered to portable condition/resource types, plus original compiled scriptlet framework and rules for four social sites (MAIN and ISOLATED worlds). Experimental list omitted; V2.4 recovery patch retained in the copied main uBlock scriptlet. No Chrome offscreen/service worker dependency. Added conservative YouTube cosmetic CSS. This is NOT the full desktop engine: redirects, header modification, regex auxiliary rules, generic/procedural cosmetic engine, dynamic filtering, and dashboard omitted. Rules/scriptlet compatibility, ad blocking, video startup and site login are unverified.
- No new playback reload/recovery loop added. Desktop ZIP not changed. No automatic list updates in this test version.

## License
Independent test build, not affiliated with uBlock Origin or Mozilla. Original notices copied into upstream-notices. GPL-3.0-or-later applies to reused uBO Lite code and this project; GeckoView MPL-2.0. Upstream source and build scripts/filter sources must be obtained for complete corresponding source before redistribution; this project does not establish full corresponding-source compliance. Original source release: https://github.com/uBlockOrigin/uBOL-home/releases/tag/2026.1127.1828 ; filter source: https://github.com/uBlockOrigin/uAssets . GeckoView: https://mozilla.github.io/geckoview/ .
