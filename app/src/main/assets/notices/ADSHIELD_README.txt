AdShield PRO 2.5 — Interface update (Edge)

Based on V2.4, whose recovery test resolved startup delay in the user’s reported test. No filtering code, rules, permissions or default filter selections changed. Added custom logo, dark/light/system appearance stored locally, and actual enabled static ruleset count (not an ad count). The monitor remains optional. Live browser tests are not performed. Extract to a new folder, disable old blockers, load unpacked, and select the same mode and filters that worked in V2.4. Keep Experimental OFF. Keep V2.4 as backup. Do not redistribute until complete corresponding source and GPL obligations are satisfied.

AdShield PRO 2.4 — Recovery isolation test (Edge)

This is a diagnostic variant, NOT a verified buffering fix. Based on V2.3. Only the default uBlock filters YouTube playback recovery IIFE is made inert; experimental filters default OFF in both manifest and ruleset metadata. All network filter JSON files and other filtering scripts remain byte-identical. Keep Experimental OFF for this test. Keep the same per-site filtering mode as V2.3. Disable V2.3 and other ad blockers, load unpacked into a separate folder, close and reopen YouTube tabs. If ads return, playback breaks, or the warning returns, stop testing and restore V2.3. Compare startup delay on several videos. The diagnostic removes all behavior of the selected recovery IIFE, including its player and request-related hooks, not just reload calls. No live browser verification.

AdShield PRO 2.3 — Fast Playback Beta (Edge)

Extract to a new folder; keep your V2.2 folder as backup. Disable V2.2 and other blockers, load unpacked the new folder in edge://extensions, open YouTube and use the same filtering mode that worked for you previously (Optimal or Complete). Verify uBlock filters – Experimental is ON in Filter Lists. Keep playback monitor OFF except when measuring. Reopen YouTube tabs. No Python needed.

Changes: the bundled experimental list is now enabled by default. Its active YouTube recovery script uses the shorter candidate sequences from the upstream Experimental 3 rule checked 2026-12-03 (uAssets blob 502a424933e064d3c3c5255909cca030ad9b5b0c). This is a narrow adaptation, not a full upstream filter refresh; all other scriptlets and network rules are retained. Local package version 2026.1127.1829 is not an upstream release; upstream engine remains 2026.1127.1828. This may reduce startup stalls, but actual Edge/YouTube playback and ad blocking have not been verified. No guaranteed zero delay. If playback worsens, disable Experimental or restore V2.2. No automatic upstream updates.

License: upstream uBlock Origin Lite, copyright Raymond Hill and contributors, GPL-3.0-or-later as stated in source files. See LICENSE.txt and original notices. Added AdShield code is GPL-3.0-or-later and included as editable source. Obtain complete corresponding upstream source, including build scripts and filter sources, before redistributing; this archive does not establish that all corresponding source is present. No official affiliation.
Upstream release: https://github.com/uBlockOrigin/uBOL-home/releases/tag/2026.1127.1828
Experimental filter source: https://github.com/uBlockOrigin/uAssets/blob/master/filters/experimental.txt
