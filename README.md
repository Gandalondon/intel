# Intel

An Android app for The Division 2's weekly Manhunt. It shows this week's three Scout objectives one at a time, decoded into plain words, so there's no need to read guide sites. Missed a scout? The season's earlier ones are there to catch up on.

Unofficial and fan-made. Not affiliated with, endorsed by or sponsored by Ubisoft.

## Get it

[Intel: Division 2 Scout Guide on Google Play](https://play.google.com/store/apps/details?id=ganda.intel) (free, no ads, no account, nothing collected). Live since 29 Nov 2026.

### Test builds (Obtainium)

Every build is also published as `Intel.apk` on this repo's releases, for trying a build before it goes to Play. Add `https://github.com/Gandalondon/intel` to Obtainium. Play and Obtainium builds are signed differently, so they can't update each other: uninstall one before installing the other.

## How it updates

- **The weekly objectives:** `weeks/current.json`. The app downloads it every time it opens or comes back to the front (from 1.0.1) and checks every few hours in the background, so new objectives never need a new build. A scheduled task writes it on Tuesdays, Wednesdays, Thursdays and Fridays and pushes it here. A GitHub Action (stale-week.yml) checks it every Wednesday morning and opens an issue if it is still last week's or not fully decoded. A new `id` resets progress to Objective 1. Offline, it shows the last week it downloaded.
- **The app:** every push to `main` that changes the app builds `Intel.apk` (Obtainium) and `Intel.aab` (Google Play) and publishes both as a release. Both are signed with Intel's key, stored as the repo secrets `SIGNING_KEYSTORE_B64` and `SIGNING_PASSWORD`, never in the code. Play re-signs the bundle with Google's key. A commit with [play] in its message (or a manual run with "play" ticked) also uploads the bundle to Play internal testing, keylessly through the shared Ganda robot account (setup: Gandalondon/sniff, android-release/play-publishing-setup.md). Tony promotes it to production in Play Console.
- **Versions:** the version is set by hand in `app/build.gradle.kts` (1.0 at launch, 1.0.1 for fixes, 1.1 for features); the build number is the GitHub run number. The app shows it as Version 1.0 (17).

## Files

- `app/`: the app (Kotlin, Jetpack Compose).
- `weeks/current.json`: this week's objectives, plus the season's earlier scouts in `past`.
- `android-release/play-listing/`: Play listing text, icon, feature graphic and screenshots, with their sources.
- `docs/style-guide.html`: the style guide. Edit `tools/style-guide/template.html`, then run `python3 tools/style-guide/make.py`.
- `docs/scout-picker.md`: decisions, Play release notes, current state and open issues.
- `CLAUDE.md`: the rules for writing each week's objectives.

Privacy policy: [gandalondon.com/intel/privacy](https://gandalondon.com/intel/privacy)
