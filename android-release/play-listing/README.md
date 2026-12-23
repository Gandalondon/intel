# Intel Play listing art

Live on Play since 23 Dec 2026 (sent for review that day): feature graphic and four phone screenshots, in this order:

1. This week's scout in plain words. (Spearfall scout 3, objective 1)
2. One objective at a time. (Spearfall scout 3, objective 3)
3. Last scout done? Here's the boss. (Red Horizon scout 11, final boss)
4. You'll know when new intel lands. (lock screen, new intel notification)

Play's AI declaration: all five are labelled as made with AI (Tony, 23 Dec). The icon is not labelled.

## How they're made

- `source/shot.html` lays out all five; `source/render.py` renders them into this folder (24-bit, no alpha). Saira Medium titles, 104 px, two lines, phone 640 px wide with its top at 440 px.
- App screens (`source/cap/`) are real captures of the app, from the **Listing capture** workflow on the `listing-art` branch (never merged into main). The debug build reads test weeks from a local server, runs on an emulator in GitHub Actions (free, as the repo is public) and commits the screens. The test weeks are real past weeks (`android-release/play-listing/capture/weeks/` on that branch). The status bar is blanked on app screens, as the emulator puts the clock where the frame's corner cuts it off.
- The lock screen is drawn (`source/lock.html`, Tony 23 Dec): charcoal like the app, Roboto, only wifi and battery, and the notification exactly as IntelCheck.kt posts it. The emulator's own lock screen had a US carrier, a busy wallpaper and a user icon.

## Next time

When the app's screens change: push to `listing-art` (merge main into it first) and the workflow recaptures in about 25 minutes. Copy `capture/out/*.png` into `source/cap/` (blank the top 100 px of the app screens), run `python3 source/render.py`, check every image at full size, then show Tony before uploading.
