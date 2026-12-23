package com.gandalondon.intel

import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap

/** listing-art branch, debug build only: a plain charcoal wallpaper for the lock screen capture (adb broadcast). */
class PlainWallpaper : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val bmp = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF1C1C1C.toInt()) }
        WallpaperManager.getInstance(ctx).setBitmap(bmp, null, true, WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM)
    }
}
