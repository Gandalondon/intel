# Scout picker (agreed and built 28 Nov 2026)

Canvas: https://claude.ai/artifact/WJNmUYFHCa3hCCvPaDo3LK (board 8 is the list, board 10 the icons, A chosen)

- Terminology: scouts, not weeks (matches the game). List reads Scout 1, Scout 2...; a missed scout's label reads Scout 2, objective 3.
- Top bar (28 Nov, as Relay): the objective label sits in the bar, level with the icons (Objective 1 left, notes icon right; a missed scout reads Scout 2, objective 3 beside the back arrow). The countdown starts level with the icon, clear of it.
- Top-right icon: the notes-page icon shared with Hlid and Forn (14 x 20 page, three lines, 28 px), square corners and solid for Intel (28 Nov: solid orange page, lines cut out in Ground). List tick and arrow 28 px (were 32). It opens the scouts screen, which is Intel's info page.
- Scouts list (board 8): big 48 px Regular labels. Scouts still to do: orange forward arrow on the right. Finished scouts: tick, full strength (no fade: a faded row reads as disabled, and Intel only knows what was ticked off in Intel). No colour for this week.
- Opening a finished scout starts it again from objective 1. The last button of a scout reads Mission accomplished.
- Bottom of the scouts screen: Version 1.0 (N) in Regular 20 (24 until 28 Nov), then Give feedback and Privacy policy as hollow square buttons, 1 px Ink stroke, centred, 56 px tall like every button, labels Saira Medium 20 (all buttons, Continue included, went from 64 and 24 to 56 and 20 on 28 Nov: they felt too big), 16 px gaps. Give feedback opens an email to tony@gandalondon.com, subject Intel feedback (version 1.0 (N)). Privacy policy opens gandalondon.com/intel/privacy (ganda repo, public/intel/privacy.html).
- Orange stays for Intel's icons (back arrow, top-right icon): the app is dark. Not drift.
- Data: weeks/current.json has `past` (the season's earlier scouts). Progress per scout in prefs: step (this week), step_<id> and done_<id> (others).
- No notification switch in the app: Android's own per-app control covers it (agreed 28 Nov).
- Version aligned with the other apps: versionName 1.0 set by hand, build = run number, shown as Version 1.0 (N).

## Play release (28 Nov 2026, state)

- Every build now also makes Intel.aab (signed with the CI key, which becomes Intel's Play upload key), published on the GitHub release beside Intel.apk.
- Play art: android-release/play-listing/ (feature graphic and four screenshots), made by source/render.py from source/screens.html and source/shot.html, after Relay's. Titles: This week's scout, decoded. / One objective at a time. / Missed a scout? Catch up. / Know when new intel drops. Feature graphic: Every scout, decoded. No art shows the app's name.
- Name: stays Intel (28 Nov, Tony checked Play: lots of Intel apps already). Play title: Intel: Division 2 Scout Guide (29 of 30 characters), matching Relay's live title, Relay: Arc Raiders Voice Guide, which passed review with the game's name in it. App id: ganda.intel (confirmed 28 Nov, in build.gradle.kts). Needs one uninstall and reinstall on Tony's phone.
- First upload needs Play Console in a signed-in browser (Tony's Mac Chrome). Optional after that: a Play service account in GitHub so builds go to internal testing automatically.

- Signing: builds 6 to 8 were each signed with a throwaway key (no SIGNING_KEYSTORE_B64 / SIGNING_PASSWORD secrets on the repo), so Obtainium updates can't install over each other. Fix when the Mac is on: make Intel's key once (it becomes the Play upload key), back it up privately, add the two secrets in the repo's GitHub settings, then one reinstall on the phone. Do it together with the app id change so there's only one reinstall.

## Next session (from 28 Nov 2026, late)

Tony's Mac must be on for 1 to 3.
1. Signing key: make Intel's key once, back it up privately, add SIGNING_KEYSTORE_B64 and SIGNING_PASSWORD to this repo's GitHub secrets (through Tony's Chrome). Until then every build has a throwaway key and Obtainium can't update over it.
2. Reinstall on Tony's phone: uninstall the old Intel (com.gandalondon.intel) and install ganda.intel from Obtainium once the key is in. Progress on the current scout is lost, which is fine.
3. First Play upload: create Intel in Play Console (Ganda London account, free, Books and reference), upload Intel.aab from the latest GitHub release, listing from the Claude Doc https://claude.ai/artifact/7RV8Txpu2qkA4w5NyECNe6 (title Intel: Division 2 Scout Guide; update the doc's title line, and its "Before submitting" list), art from android-release/play-listing, privacy link https://gandalondon.com/intel/privacy. Tony presses Send for review.
4. Optional: Play service account so GitHub uploads each build to internal testing (works for all his apps).
5. Relay repo: android-release/play-listing/arcrelay-play-listing-text.txt still has the old title; the live one is Relay: Arc Raiders Voice Guide.
6. Intel's style guide (tools/style-guide/template.html, then make.py): add the button spec (56 tall, Medium 20, ghost buttons 1 px Ink) and the notes icon.
7. Shared app patterns page in the ganda repo: built from the real code of Hlid, Forn, Sniff, Relay and Intel; documents each as it is, never redesigns. Known differences so far: foot buttons (Hlid 56 pill, Forn 64 pill, Relay filled cards with arrows, Intel 56 square), icon colour (ink in Hlid and Forn, orange in Intel and Relay), version line placement.
8. After the reinstall, check on the phone: 56 px buttons with 20 px labels, Objective label level with the notes icon, a missed scout's label beside the back arrow.
