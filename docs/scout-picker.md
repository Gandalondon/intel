# Scout picker (agreed and built 28 Nov 2026)

Canvas: https://claude.ai/artifact/WJNmUYFHCa3hCCvPaDo3LK (board 8 is the list, board 10 the icons, A chosen)

- Terminology: scouts, not weeks (matches the game). List reads Scout 1, Scout 2...; a missed scout's label reads Scout 2, objective 3.
- Top bar (28 Nov, as Relay): the objective label sits in the bar, level with the icons (Objective 1 left, notes icon right; a missed scout reads Scout 2, objective 3 beside the back arrow). The countdown starts level with the icon, clear of it.
- Top-right icon: the notes-page icon shared with Hlid and Forn (14 x 20 page, three lines, 1.5 stroke, 28 px), square corners for Intel, in orange. It opens the scouts screen, which is Intel's info page.
- Scouts list (board 8): big 48 px Regular labels. Scouts still to do: orange forward arrow on the right. Finished scouts: tick, full strength (no fade: a faded row reads as disabled, and Intel only knows what was ticked off in Intel). No colour for this week.
- Opening a finished scout starts it again from objective 1. The last button of a scout reads Mission accomplished.
- Bottom of the scouts screen: Version 1.0 (6) in Regular 24, then Give feedback and Privacy policy as hollow square buttons, 1 px Ink stroke, centred, same type as Continue (Saira Medium 24), 56 px tall (64 felt too big next to Continue; 28 Nov), 16 px gaps. Give feedback opens an email to tony@gandalondon.com, subject Intel feedback (version 1.0 (N)). Privacy policy opens gandalondon.com/intel/privacy (ganda repo, public/intel/privacy.html).
- Orange stays for Intel's icons (back arrow, top-right icon): the app is dark. Not drift.
- Data: weeks/current.json has `past` (the season's earlier scouts). Progress per scout in prefs: step (this week), step_<id> and done_<id> (others).
- No notification switch in the app: Android's own per-app control covers it (agreed 28 Nov).
- Version aligned with the other apps: versionName 1.0 set by hand, build = run number, shown as Version 1.0 (N).

## Play release (28 Nov 2026, state)

- Every build now also makes Intel.aab (signed with the CI key, which becomes Intel's Play upload key), published on the GitHub release beside Intel.apk.
- Play art: android-release/play-listing/ (feature graphic and four screenshots), made by source/render.py from source/screens.html and source/shot.html, after Relay's. Titles: This week's scout, decoded. / One objective at a time. / Missed a scout? Catch up. / Know when new intel drops. Feature graphic: Every scout, decoded. No art shows the app's name.
- Name: stays Intel (28 Nov, Tony checked Play: lots of Intel apps already). Play title: Intel: Division 2 Scout Guide (29 of 30 characters), matching Relay's live title, Relay: Arc Raiders Voice Guide, which passed review with the game's name in it. App id still to confirm (ganda.intel proposed; one reinstall, permanent once on Play).
- First upload needs Play Console in a signed-in browser (Tony's Mac Chrome). Optional after that: a Play service account in GitHub so builds go to internal testing automatically.

- Signing: builds 6 to 8 were each signed with a throwaway key (no SIGNING_KEYSTORE_B64 / SIGNING_PASSWORD secrets on the repo), so Obtainium updates can't install over each other. Fix when the Mac is on: make Intel's key once (it becomes the Play upload key), back it up privately, add the two secrets in the repo's GitHub settings, then one reinstall on the phone. Do it together with the app id change so there's only one reinstall.
