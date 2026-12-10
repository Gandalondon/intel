package com.gandalondon.intel

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

// Tokens from docs/style-guide.html
private val Ground = Color(0xFF1C1C1C)
private val Ink = Color(0xFFF2EFEA)
private val Orange = Color(0xFFFF6C10)
private val OnOrange = Color(0xFF1C1C1C)
private val Saira = FontFamily(Font(R.font.saira_regular, FontWeight.Normal), Font(R.font.saira_medium, FontWeight.Medium))

private const val PRIVACY_URL = "https://gandalondon.com/intel/privacy"
private const val FEEDBACK_EMAIL = "tony@gandalondon.com"

// One scout: its objectives, plus the season's final boss after the last one (final scout only).
/** "Not decoded yet..." placeholder: no Continue, so it can't be ticked off before it's real. */
private fun undecoded(t: String) = t.startsWith("Not decoded")

data class Scout(val id: String, val number: Int, val tasks: List<String>, val finale: String?) {
    val steps get() = tasks + listOfNotNull(finale)
}

// The file the app downloads: this week's scout, the season's earlier scouts (past), the countdown.
// next: date the next intel drops (defaults to next Tuesday). ended: replaces the countdown between seasons.
data class Week(val current: Scout, val past: List<Scout>, val next: LocalDate?, val ended: String?) {
    val all get() = (past + current).sortedBy { it.number }
}

private fun scoutOf(o: JSONObject, fallbackNumber: Int): Scout {
    val t = o.getJSONArray("tasks")
    return Scout(
        o.getString("id"), o.optInt("scout", fallbackNumber),
        List(t.length()) { t.getString(it) },
        o.optString("finale").ifBlank { null },
    )
}

private fun parse(json: String): Week? = try {
    val o = JSONObject(json)
    val p = o.optJSONArray("past") ?: JSONArray()
    Week(
        scoutOf(o, 0),
        List(p.length()) { scoutOf(p.getJSONObject(it), it + 1) },
        o.optString("next").ifBlank { null }?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        o.optString("ended").ifBlank { null },
    )
} catch (e: Exception) { null }

/** No widows (Tony's rule): the last two words share a line, joined by a non-breaking space. */
private fun noWidow(t: String): String {
    val i = t.trimEnd().lastIndexOf(' ')
    return if (i <= 0) t else t.substring(0, i) + '\u00A0' + t.substring(i + 1)
}

private fun countdown(next: LocalDate?): String {
    val today = LocalDate.now()
    val date = next ?: today.with(TemporalAdjusters.next(DayOfWeek.TUESDAY))
    val days = ChronoUnit.DAYS.between(today, date)
    return when {
        // Drop day reached but the new week is not in yet (guides still decoding, time zones)
        days <= 0 -> "Collecting intel. Check back later."
        days == 1L -> "Next intel arriving tomorrow."
        else -> "Next intel arriving in $days days."
    }
}

// Icons: 24 grid. Back arrow and check are Material Symbols; the notes page is the info icon shared
// with Hlid and Forn (14 x 20 page, three lines), square-cornered and solid for Intel (28 Nov: solid orange page, lines cut out).
private fun filled(d: String, c: Color) = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    .addPath(pathData = addPathNodes(d), fill = SolidColor(c)).build()
private val BackIcon = filled("M7.825 13l5.6 5.6L12 20l-8-8 8-8 1.425 1.4-5.6 5.6H20v2z", Orange)
private val ArrowIcon = filled("M16.175 13H4v-2h12.175l-5.6-5.6L12 4l8 8-8 8-1.425-1.4z", Orange)
private val TickIcon = filled("M9.55 18l-5.7-5.7 1.425-1.425L9.55 15.15l9.175-9.175L20.15 7.4z", Ink)
private val NotesIcon = ImageVector.Builder(defaultWidth = 28.dp, defaultHeight = 28.dp, viewportWidth = 24f, viewportHeight = 24f)
    .addPath(pathData = addPathNodes("M4.25 1.25h15.5v21.5H4.25z"), fill = SolidColor(Orange))
    .addPath(pathData = addPathNodes("M9 8h6 M9 11.5h6 M9 15h4"), stroke = SolidColor(Ground),
        strokeLineWidth = 1.5f, strokeLineCap = StrokeCap.Square).build()

private sealed interface Screen {
    data object Current : Screen
    data object Scouts : Screen
    data class Past(val id: String) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AColor.TRANSPARENT),
        )
        setContent { App(this) }
        IntelCheck.schedule(this)
        // Ask once for notifications (Android 13+), so new intel can say when it is in
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            val prefs = getSharedPreferences("intel", Context.MODE_PRIVATE)
            if (!prefs.getBoolean("asked", false)) {
                prefs.edit().putBoolean("asked", true).apply()
                registerForActivityResult(ActivityResultContracts.RequestPermission()) {}
                    .launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

/** Version 1.0 (115): hand-set version, GitHub run number as the build. Same in every app. */
private fun versionLine(ctx: Context): String = runCatching {
    val info = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
    val build = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()
    "Version ${info.versionName} ($build)"
}.getOrDefault("")

@Composable
private fun App(ctx: Context) {
    val prefs = remember { ctx.getSharedPreferences("intel", Context.MODE_PRIVATE) }
    var week by remember { mutableStateOf(prefs.getString("week", null)?.let(::parse)) }
    // Progress on this week's scout: "step" (kept from earlier builds). Earlier scouts: "step_<id>".
    var step by remember { mutableIntStateOf(prefs.getInt("step", 0)) }
    var failed by remember { mutableStateOf(false) }
    var screen by remember { mutableStateOf<Screen>(Screen.Current) }
    var pastStep by remember { mutableIntStateOf(0) }
    var doneTick by remember { mutableIntStateOf(0) } // bumps to redraw ticks after a change

    // Fetch this week's file on every open, and again whenever Intel comes back to the front,
    // so a week that lands while the app sits in the background still shows.
    // A new id means a new week: start again at objective 1.
    var opened by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { opened++ }
    LaunchedEffect(opened) {
        if (opened == 0) return@LaunchedEffect // wait for the first resume, so the first open fetches once
        val text = withContext(Dispatchers.IO) { fetchWeek() }
        val fresh = text?.let(::parse)
        if (fresh == null) { failed = true; return@LaunchedEffect }
        // Seen it here, so the background check need not announce it
        if (isDecoded(JSONObject(text))) markSeen(ctx, fresh.current.id)
        val old = week?.current
        if (fresh.current.id != old?.id) {
            // Keep last week's progress under its own id, so it shows right in the scouts list
            if (old != null) prefs.edit().putInt("step_${old.id}", step).apply()
            step = 0
            prefs.edit().putInt("step", 0).apply()
        }
        week = fresh
        prefs.edit().putString("week", text).apply()
    }

    fun isDone(s: Scout): Boolean {
        doneTick // read so ticks redraw
        if (prefs.getBoolean("done_${s.id}", false)) return true
        val at = if (s.id == week?.current?.id) step else prefs.getInt("step_${s.id}", 0)
        return s.steps.isNotEmpty() && at >= s.steps.size
    }
    fun markDone(s: Scout) { prefs.edit().putBoolean("done_${s.id}", true).apply(); doneTick++ }
    fun go(to: Int) { step = to; prefs.edit().putInt("step", to).apply() }

    val w = week
    val cur = w?.current
    val total = cur?.steps?.size ?: 0

    BackHandler(enabled = when (val s = screen) {
        Screen.Current -> w != null && step in 1 until total
        else -> true
    }) {
        when (val s = screen) {
            Screen.Current -> go(step - 1)
            Screen.Scouts -> screen = Screen.Current
            is Screen.Past -> if (pastStep > 0) pastStep-- else screen = Screen.Scouts
        }
    }

    val taskStyle = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Normal, fontSize = 48.sp, lineHeight = 55.sp,
        letterSpacing = (-0.01).em, color = Ink, lineBreak = LineBreak.Paragraph)
    val smallStyle = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 32.sp,
        letterSpacing = (-0.01).em)
    val noRipple = remember { MutableInteractionSource() }

    Column(
        Modifier.fillMaxSize().background(Ground).safeDrawingPadding()
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp)
    ) {
        // Top bar: 48 high, text top-aligned with the icons as in Relay. Back arrow top left on inner screens
        // (a missed scout's label sits beside it), this week's label top left with the notes icon top right.
        val pastScout = (screen as? Screen.Past)?.let { p -> w?.all?.firstOrNull { it.id == p.id } }
        val barLabel: String? = when {
            screen == Screen.Current && w != null && step < total ->
                if (step < cur!!.tasks.size) "Objective ${step + 1}" else "Final boss"
            pastScout != null -> {
                val i = pastStep.coerceIn(0, pastScout.steps.lastIndex.coerceAtLeast(0))
                if (i < pastScout.tasks.size) "Scout ${pastScout.number}, objective ${i + 1}" else "Scout ${pastScout.number}, final boss"
            }
            else -> null
        }
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            if (screen != Screen.Current) {
                IconButton(BackIcon, if (screen is Screen.Past) "Back to scouts" else "Back", 24, Modifier.offset(x = (-12).dp)) {
                    screen = if (screen is Screen.Past) Screen.Scouts else Screen.Current
                }
                if (barLabel != null) Spacer(Modifier.size(4.dp))
            }
            if (barLabel != null) Text(barLabel, style = smallStyle.copy(color = Orange),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            Spacer(Modifier.weight(1f))
            if (screen == Screen.Current) {
                IconButton(NotesIcon, "Scouts and info", 28, Modifier.offset(x = 12.dp)) { screen = Screen.Scouts }
            }
        }

        when (val s = screen) {
            Screen.Scouts -> ScoutsScreen(
                scouts = w?.all ?: emptyList(), isDone = ::isDone, taskStyle = taskStyle, smallStyle = smallStyle,
                version = versionLine(ctx), interaction = noRipple,
                onOpen = { sc ->
                    if (sc.id == cur?.id) {
                        // Opening a finished scout starts it again from objective 1
                        if (step >= total) go(0)
                        screen = Screen.Current
                    } else {
                        val at = prefs.getInt("step_${sc.id}", 0)
                        pastStep = if (isDone(sc) || at >= sc.steps.size) 0 else at
                        screen = Screen.Past(sc.id)
                    }
                },
                onFeedback = {
                    val subject = Uri.encode("Intel feedback (${versionLine(ctx).removePrefix("Version ").let { "version $it" }})")
                    runCatching { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$FEEDBACK_EMAIL?subject=$subject"))) }
                },
                onPrivacy = { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_URL))) } },
            )

            is Screen.Past -> {
                val sc = w?.all?.firstOrNull { it.id == s.id }
                if (sc == null) { screen = Screen.Scouts } else {
                    val steps = sc.steps
                    val i = pastStep.coerceIn(0, steps.lastIndex.coerceAtLeast(0))
                    Column(Modifier.weight(1f).padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
                        Text(noWidow(steps.getOrElse(i) { "" }), style = taskStyle)
                    }
                    if (!undecoded(steps.getOrElse(i) { "" })) MainButton(if (i >= steps.lastIndex) "Mission accomplished" else "Continue", smallStyle, noRipple) {
                        if (i >= steps.lastIndex) {
                            markDone(sc); prefs.edit().putInt("step_${sc.id}", steps.size).apply()
                            screen = Screen.Scouts
                        } else { pastStep = i + 1; prefs.edit().putInt("step_${sc.id}", i + 1).apply() }
                    }
                }
            }

            Screen.Current -> {
                // A task sits under its label; the countdown (no label) starts level with the notes icon, clear of it.
                val solo = w == null || step >= total
                Column(Modifier.weight(1f)
                    .then(if (solo) Modifier.offset(y = (-48).dp).padding(end = 48.dp) else Modifier.padding(top = 8.dp))
                    .semantics { liveRegion = LiveRegionMode.Polite }) {
                    when {
                        w == null && !failed -> {}
                        w == null -> Text(noWidow("No intel yet. Connect to the internet and open Intel again."), style = taskStyle)
                        step < total -> Text(noWidow(cur!!.steps[step]), style = taskStyle)
                        else -> Text(noWidow(w.ended ?: countdown(w.next)), style = taskStyle)
                    }
                }
                if (w != null && step < total && !undecoded(cur!!.steps[step])) {
                    MainButton(if (step == total - 1) "Mission accomplished" else "Continue", smallStyle, noRipple) {
                        if (step == total - 1) markDone(cur!!)
                        go(step + 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun IconButton(icon: ImageVector, label: String, size: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.size(48.dp).semantics { contentDescription = label }
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Image(rememberVectorPainter(icon), contentDescription = null, modifier = Modifier.size(size.dp)) }
}

// Buttons (28 Nov): all 56 tall, labels Saira Medium 20.
@Composable
private fun MainButton(text: String, style: TextStyle, interaction: MutableInteractionSource, onClick: () -> Unit) {
    Spacer(Modifier.height(16.dp))
    Box(
        Modifier.fillMaxWidth().height(56.dp).background(Orange)
            // No pressed effect: the screen changing is the feedback (style guide)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, style = style.copy(color = OnOrange, fontSize = 20.sp, lineHeight = 28.sp), textAlign = TextAlign.Center) }
}

@Composable
private fun GhostButton(text: String, style: TextStyle, interaction: MutableInteractionSource, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(56.dp).border(1.dp, Ink)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, style = style.copy(color = Ink, fontSize = 20.sp, lineHeight = 28.sp), textAlign = TextAlign.Center) }
}

/** Intel's info page: the season's scouts (arrow to do, tick when finished), then version, Give feedback, Privacy policy. */
@Composable
private fun androidx.compose.foundation.layout.ColumnScope.ScoutsScreen(
    scouts: List<Scout>, isDone: (Scout) -> Boolean, taskStyle: TextStyle, smallStyle: TextStyle, version: String,
    interaction: MutableInteractionSource, onOpen: (Scout) -> Unit, onFeedback: () -> Unit, onPrivacy: () -> Unit,
) {
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(top = 16.dp)) {
        scouts.forEach { sc ->
            val done = isDone(sc)
            Row(
                Modifier.fillMaxWidth().height(48.dp)
                    .semantics { contentDescription = "Scout ${sc.number}" + if (done) ", done" else "" }
                    .clickable(interactionSource = interaction, indication = null) { onOpen(sc) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Scout ${sc.number}", style = smallStyle.copy(color = Ink), modifier = Modifier.weight(1f))
                Image(rememberVectorPainter(if (done) TickIcon else ArrowIcon), contentDescription = null, modifier = Modifier.size(24.dp))
            }
        }
    }
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (version.isNotEmpty()) Text(version, style = smallStyle.copy(color = Ink, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp))
        GhostButton("Give feedback", smallStyle, interaction, onFeedback)
        GhostButton("Privacy policy", smallStyle, interaction, onPrivacy)
    }
}
