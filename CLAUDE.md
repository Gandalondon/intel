# Intel: notes for Claude

Read `docs/style-guide.html` before changing anything visual. Tony's rules: one task text size (Regular 48, labels Medium 24), buttons 56 tall with Medium 20 labels, scouts list Medium 24 (tappable, like buttons) in 48 px rows with 24 px icons, version line Regular 16 (always the smallest text), charcoal #1C1C1C ground, sentence case, no eyebrows except "Objective N", no grey text, square corners, 8 px grid, UK English, no em dashes.

## Writing the week (`weeks/current.json`)

The in-game objectives are deliberately cryptic ("civilians are being hunted in East Mall" means a Hostage Rescue), and each one only unlocks after the last is done. The community decodes them, so the guides are the source:

1. Read the week's decoders: Destructoid and Sportskeeda ("Division 2 <season> week <n> Manhunt"), plus Reddit's r/thedivision weekly threads.
2. Write only what at least two sources agree on. If they differ on a detail (one specific control point), keep it general ("any Black Tusk control point").
3. Each task: one block, verb and count first, always name the faction and the activity type in plain words (Hostage Rescue, Resource Convoy, Control Point), and always say which city a district is in (DC or New York, e.g. "Southwest, DC"), since both maps are in the game. A place or tip only if it saves time. About 120 characters max. Rewrite, never copy.
4. If an objective is not decoded yet, say so plainly ("Not decoded yet. Check again on Thursday.") and check again later in the week.
5. New week: first move the old week into `past` (keep its `id`, `scout`, `tasks` and `finale`, drop the rest), so the app's scouts list can offer missed scouts. A new season starts `past` empty. Then the new `id` (season plus scout number), `scout`, `live` date (the Tuesday), `next` (the following Tuesday, so the app can count down), `sources`. Remove `finale` and `ended` unless the rules below apply.
6. Final scout of a season: finishing it unlocks the season's final boss straight away, not the following Tuesday. Put the boss in `finale`: name, faction, place and how to start it ("Take down <boss>, the <faction> boss, at <place>. Fast travel from the Manhunt tab."). The app shows it after the last objective, labelled "Final boss", with a Mission accomplished button. Seasons usually run 11 scouts (Red Horizon had 11), but not always (Mutiny had 12), so from scout 11 onwards check every week whether this is the last one: the guides call it the final scout or the season's climax, and Ubisoft's season page lists the length. If you cannot confirm it, use `finale`: "Finished? Check the Manhunt tab for the final boss."
7. After the last scout, or between seasons when there is no new scout: keep the last week in place and set `ended` to say the season is over and when the next one starts, if announced ("That's Red Horizon finished. The next season has no start date yet."). `ended` replaces the "Next intel arriving in N days" countdown.
