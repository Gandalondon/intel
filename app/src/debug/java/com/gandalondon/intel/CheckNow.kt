package com.gandalondon.intel

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

/** listing-art branch, debug build only: runs Intel's real background check now (adb broadcast), for the lock screen capture. */
class CheckNow : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        WorkManager.getInstance(ctx).enqueue(OneTimeWorkRequestBuilder<IntelCheck>().build())
    }
}
