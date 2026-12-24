# Scout picker (agreed and built 28 Nov 2026)

Canvas: https://claude.ai/artifact/WJNmUYFHCa3hCCvPaDo3LK (board 8 is the list, board 10 the icons, A chosen)

- Terminology: scouts, not weeks (matches the game). List reads Scout 1, Scout 2...; a missed scout's label reads Scout 2, objective 3.
- Top bar (28 Nov, as Relay): the objective label sits in the bar, level with the icons (Objective 1 left, notes icon right; a missed scout reads Scout 2, objective 3 beside the back arrow). The countdown starts level with the icon, clear of it.
- Top-right icon: the notes-page icon shared with Hlid and Forn (14 x 20 page, three lines, 28 px), square corners and solid for Intel (28 Nov: solid orange page, lines cut out in Ground). List tick and arrow 24 px, the back arrow size (28 Nov; were 32, then 28). It opens the scouts screen, which is Intel's info page.
- Scouts list (board 8): labels Medium 24 (tappable things are Medium) in 48 px rows, level with the 24 px tick and arrow (28 Nov, option C; were 48 px in 72 px rows). Scouts still to do: orange forward arrow on the right. Finished scouts: tick, full strength (no fade: a faded row reads as disabled, and Intel only knows what was ticked off in Intel). No colour for this week.
- Opening a finished scout starts it again from objective 1. The last button of a scout reads Mission accomplished.
- Bottom of the scouts screen: Version 1.0 (N) in Regular 16, always the smallest text (as Relay), then Give feedback and Privacy policy as hollow square buttons, 1 px Ink stroke, centred, 56 px tall like every button, labels Saira Medium 20 (all buttons, Continue included, went from 64 and 24 to 56 and 20 on 28 Nov: they felt too big), 16 px gaps. Give feedback opens an email to tony@gandalondon.com, subject Intel feedback (version 1.0 (N)). Privacy policy opens gandalondon.com/intel/privacy (ganda repo, public/intel/privacy.html).
- Orange stays for Intel's icons (back arrow, top-right icon): the app is dark. Not drift.
- Data: weeks/current.json has `past` (the season's earlier scouts). Progress per scout in prefs: step (this week), step_<id> and done_<id> (others).
- No notification switch in the app: Android's own per-app control covers it (agreed 28 Nov).
- Version aligned with the other apps: versionName 1.0 set by hand, build = run number, shown as Version 1.0 (N).

## Play release (28 Nov 2026, state)

- Every build now also makes Intel.aab (signed with the CI key, which becomes Intel's Play upload key), published on the GitHub release beside Intel.apk.
- Play art: android-release/play-listing/ (feature graphic and four screenshots), made by source/render.py from source/screens.html and source/shot.html, after Relay's. Titles: This week's scout, decoded. / One objective at a time. / Missed a scout? Catch up. / Know when new intel drops. Feature graphic: Every scout, decoded. No art shows the app's name.
- **24 Dec 2026: Play title changes to Intel: Division 2 Manhunt (Tony's yes).** The weekly guides people search for are all called Manhunt guides. Repo updated; Play Console still to do (his Mac and Chrome were off). The app is still called Intel, and older notes below keep the old title.
- Name: stays Intel (28 Nov, Tony checked Play: lots of Intel apps already). Play title: Intel: Division 2 Scout Guide (29 of 30 characters), matching Relay's live title, Relay: Arc Raiders Voice Guide, which passed review with the game's name in it. App id: ganda.intel (confirmed 28 Nov, in build.gradle.kts). Needs one uninstall and reinstall on Tony's phone.
- First upload needs Play Console in a signed-in browser (Tony's Mac Chrome). Optional after that: a Play service account in GitHub so builds go to internal testing automatically.

- Signing: builds 6 to 8 were each signed with a throwaway key (no SIGNING_KEYSTORE_B64 / SIGNING_PASSWORD secrets on the repo), so Obtainium updates can't install over each other. Fix when the Mac is on: make Intel's key once (it becomes the Play upload key), back it up privately, add the two secrets in the repo's GitHub settings, then one reinstall on the phone. Do it together with the app id change so there's only one reinstall.

## Play submission (28 Nov 2026, morning)

- Signing: Intel's key made 28 Nov (alias intel, PKCS12, SHA-256 97:BD:F7:38:...:D4:A2). Secrets SIGNING_KEYSTORE_B64 and SIGNING_PASSWORD are on the repo; the keystore and password were sent to Tony to keep in his password manager. Build 13 onwards is signed with it.
- Target API 36 (Play requires it for new apps since 31 Aug 2026), AGP 8.9.1. First Play build: 1.0 (13).
- Fixes from the pre-release check: notification no longer says "Three new objectives"; notes icon shows offline; Not decoded objectives have no Continue; live date is the Tuesday.
- Play Console (Ganda London): app created as Intel: Division 2 Scout Guide, ganda.intel, free. App content all declared: no ads, no sign-in, no ad ID, not government, no financial or health features, 18 and over, no data collected, IARC all-no (All other app types), trader status inherited. Category Books and reference, contact tony@gandalondon.com, site gandalondon.com. Listing text from the Claude Doc (bullet added for catching up on missed scouts). Icon android-release/play-listing/intel-play-icon-512.png (rendered from the launcher icon), feature graphic, screenshots 1 to 4. 178 countries.
- Release: shrinking (R8) on from build 14, so the AAB is 2.1 MB and Claude can upload it. Production release 1.0 (17), notes: First release. This week's Manhunt scout, decoded, one objective at a time. Missed one? Earlier scouts from the season are there to catch up on. Only warning: no native debug symbols (harmless). Listing screenshots are the build 17 renders (version 1.0 (17)).
- Late changes 28 Nov (builds 15 to 17): scouts list Medium 24 in 48 px rows, tick and arrow 24 px like the back arrow, version line Regular 16 (smallest text, as Relay), no widows in task and countdown text (last two words joined by a non-breaking space).
- Colour rule for the style guide: Orange = your next move (main button, back arrow, notes icon, arrow on a scout to do); White = everything else (text, ticks, secondary ghost buttons). In code the White token is still called Ink.
- 28 Nov 09:4x: 1.0 (17) sent for review by Tony (Changes in review). Managed publishing is off, so it goes live once Google approves.
- 29 Nov 2026: LIVE on Google Play (seen by Tony 23:47): Intel: Division 2 Scout Guide, Ganda London, PEGI 3, What's new shows the release notes. Next: Tony switches his phone from the Obtainium build to the Play build (different signing, so uninstall first) and removes Intel from Obtainium.
- Image alt text: Play Console's asset panel had no alt text field (checked 28 Nov); the text stays in android-release/play-listing/intel-play-alt-text.txt.

## State (2 Dec 2026, end of session)

- Live on Google Play since 29 Nov: Intel: Division 2 Scout Guide (ganda.intel), 1.0 (17). About 3 installs by 2 Dec (one is Tony's). Tony's phone runs the Play build (Obtainium build uninstalled).
- Weekly content: scheduled task "Intel weekly objectives" runs 12:36 and 18:36 Tue to Fri (London; Wednesday added 10 Dec as a buffer), writes weeks/current.json and pushes. No app update needed for new weeks; the app notifies players once all three tasks are decoded.
- Tip rules (2 Dec, after a wrong "Hyena-held control point" tip): kill tasks suggest a mission of that faction in that district (Tony tested Bank Headquarters for Hyenas in Downtown West), never a control point. Other tips need two sources giving the same tip. Both are in CLAUDE.md and the scheduled task's prompt.
- Spearfall's in-game track shows 13 weeks (more than the usual 11 scouts).
- Weekly Play stats: scheduled task "Play stats (all apps)", Mondays 09:43, covers Intel, Sniff, Relay, Hlid and Forn (needs the Mac and Chrome). First run with every app: 7 Dec.
- Checks: play-release-check skill before any Play upload; knock-on check at every handover (Tony's rule).

## Open issues (knock-on check, 2 Dec)

1. Done 2 Dec: README.md rewritten for the Play release (Play link first, Obtainium for test builds, signing and versions).
2. Done 2 Dec: Claude Doc listing (7RV8Txpu2qkA4w5NyECNe6) now matches Play: title, reasoning (Relay precedent), missed-scouts bullet, PEGI 3, the four screenshots, privacy page link, checklist ticked. One item left unticked: an in-app sources and disclaimer line was never built (disclaimer is in the listing only). Optional, Play approved it as is.
3. Tip rules not tested yet: Thursday 3 Dec's runs changed nothing (scout 2 already fully decoded, no tips, nothing wrong in it). Next real test is scout 3 on Tuesday 8 Dec; a check is scheduled for 8 Dec 19:05 ("Check Intel's scout 3 tips"). Note: CLAUDE.md step 1 names only Destructoid and Sportskeeda, the scheduled task also uses KeenGamer and backups; align if it causes confusion.
4. Obtainium builds and Play builds have different signing keys, so they can't update each other. Test builds via Obtainium still work on a phone without the Play version.
5. ganda repo docs/app-patterns.html: fill the "Not checked yet" cells from Sniff's and Relay's code.
6. Optional: a Play service account so each GitHub build uploads to Play's internal testing by itself (would replace the browser upload; works for all apps; needs Tony at the Mac about 20 minutes).
7. R8 shrinking is on in Intel only; Sniff, Relay, Hlid and Forn could turn it on at their next release (Sniff needs keep rules for its billing plugin first).

## Cloud Play publishing (6 Dec 2026)

- A commit with [play] in its message (or a manual run with "play" ticked) builds, signs with the existing SIGNING_KEYSTORE_B64 / SIGNING_PASSWORD secrets and uploads to Play internal testing through the shared keyless Ganda robot account (setup: Gandalondon/sniff, android-release/play-publishing-setup.md). Tony promotes to production in Play Console.
- First upload: 1.0 (18), run 18, landed on internal testing. A [play] commit that only touches docs, weeks or *.md files does not build (paths-ignore), so nothing uploads; use the manual run instead.

## Missed week (10 Dec 2026)

- Both Tuesday 8 Dec runs failed on a usage limit, so Intel showed Scout 2 until Tony's manual run at 00:59 on 10 Dec. Phones that had Intel open in the background kept Scout 2 even after that, because the app only fetched on a cold start.
- Fixes: Wednesday runs (12:36 and 18:36) as a buffer; a stale-week alarm (.github/workflows/stale-week.yml, Wednesdays 09:17 UTC, opens an issue "Intel week not updated" if current.json is not this week's or not fully decoded; no Claude needed); 1.0.1 fetches the week on every resume, not just at launch. Pull to refresh not added (not needed once resume fetches).

## Production from the phone (10 Dec 2026)

- Tony wants releases to go out without opening Play Console. build.yml: [prod] in the commit message (or a manual run with "production" ticked) uploads straight to the production track; [play] still means internal testing. Google still reviews every production release.
- Needs a one-time Play Console permission: Users and permissions, github-play-uploader@ganda-play-publishing.iam.gserviceaccount.com, Intel, "Release to production, exclude devices, and use Play App Signing". Granted by Tony 10 Dec 2026; first production release from here: 1.0.1 (20), run 20, sent to Google for review.
