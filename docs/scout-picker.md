# Scout picker (agreed and built 28 Nov 2026)

Canvas: https://claude.ai/artifact/WJNmUYFHCa3hCCvPaDo3LK (board 8 is the list, board 10 the icons, A chosen)

- Terminology: scouts, not weeks (matches the game). List reads Scout 1, Scout 2...; a missed scout's label reads Scout 2, objective 3.
- Top-right icon: the notes-page icon shared with Hlid and Forn (14 x 20 page, three lines, 1.5 stroke, 28 px), square corners for Intel, in orange. It opens the scouts screen, which is Intel's info page.
- Scouts list (board 8): big 48 px Regular labels. Scouts still to do: orange forward arrow on the right. Finished scouts: tick, full strength (no fade: a faded row reads as disabled, and Intel only knows what was ticked off in Intel). No colour for this week.
- Opening a finished scout starts it again from objective 1. The last button of a scout reads Mission accomplished.
- Bottom of the scouts screen: Version 1.0 (6) in Regular 24, then Give feedback and Privacy policy as hollow square buttons, 1 px Ink stroke, centred, same type as Continue (Saira Medium 24), 64 px tall, 16 px gaps. Give feedback opens an email to tony@gandalondon.com, subject Intel feedback (version 1.0 (N)). Privacy policy opens gandalondon.com/intel/privacy (ganda repo, public/intel/privacy.html).
- Orange stays for Intel's icons (back arrow, top-right icon): the app is dark. Not drift.
- Data: weeks/current.json has `past` (the season's earlier scouts). Progress per scout in prefs: step (this week), step_<id> and done_<id> (others).
- No notification switch in the app: Android's own per-app control covers it (agreed 28 Nov).
- Version aligned with the other apps: versionName 1.0 set by hand, build = run number, shown as Version 1.0 (N).
