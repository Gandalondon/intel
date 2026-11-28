package com.gandalondon.intel

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

const val WEEK_URL = "https://raw.githubusercontent.com/Gandalondon/intel/main/weeks/current.json"
private const val CHANNEL = "new_intel"

fun fetchWeek(): String? = try {
    val c = URL("$WEEK_URL?t=${System.currentTimeMillis() / 60000}").openConnection() as HttpURLConnection
    c.connectTimeout = 8000; c.readTimeout = 8000; c.useCaches = false
    c.inputStream.bufferedReader().use { it.readText() }
} catch (e: Exception) { null }

/** A week counts as in once every task is decoded. */
fun isDecoded(json: JSONObject): Boolean {
    val t = json.optJSONArray("tasks") ?: return false
    return t.length() > 0 && (0 until t.length()).none { t.getString(it).startsWith("Not decoded") }
}

/** The person has seen this week, so there is nothing to tell them about it. */
fun markSeen(ctx: Context, id: String) {
    ctx.getSharedPreferences("intel", Context.MODE_PRIVATE).edit().putString("notified", id).apply()
}

/** Checks for a new week every few hours and says so once its objectives are decoded. */
class IntelCheck(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val text = withContext(Dispatchers.IO) { fetchWeek() } ?: return Result.retry()
        val json = runCatching { JSONObject(text) }.getOrNull() ?: return Result.success()
        val id = json.optString("id").ifBlank { return Result.success() }
        val prefs = applicationContext.getSharedPreferences("intel", Context.MODE_PRIVATE)
        val last = prefs.getString("notified", null)
        if (id == last || !isDecoded(json)) return Result.success()
        markSeen(applicationContext, id)
        // First check after install: the current week is already on screen, so stay quiet.
        if (last == null) return Result.success()

        val season = json.optString("season")
        val scout = json.optInt("scout", 0)
        val body = if (season.isNotBlank() && scout > 0) "$season scout $scout is decoded. Three new objectives."
        else "This week's objectives are decoded."
        notify(applicationContext, body)
        return Result.success()
    }

    companion object {
        fun schedule(ctx: Context) {
            val request = PeriodicWorkRequestBuilder<IntelCheck>(3, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork("intel-check", ExistingPeriodicWorkPolicy.KEEP, request)
        }

        private fun notify(ctx: Context, body: String) {
            if (android.os.Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
            val nm = ctx.getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel(CHANNEL, "New intel", NotificationManager.IMPORTANCE_DEFAULT))
            val open = PendingIntent.getActivity(
                ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val n = NotificationCompat.Builder(ctx, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(0xFFFF6C10.toInt())
                .setContentTitle("New intel")
                .setContentText(body)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
            runCatching { NotificationManagerCompat.from(ctx).notify(1, n) }
        }
    }
}
