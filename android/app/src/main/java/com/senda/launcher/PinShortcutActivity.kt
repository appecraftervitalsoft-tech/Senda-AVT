package com.senda.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import com.senda.launcher.data.AppRepository
import com.senda.launcher.data.LauncherPrefs
import com.senda.launcher.model.SavedWebShortcut

class PinShortcutActivity : Activity() {

    companion object {
        const val ACTION_SHORTCUT_ADDED = "com.senda.launcher.ACTION_SHORTCUT_ADDED"
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            handleShortcutRequest(intent)
        } catch (_: Throwable) {
        }
        finish()
    }

    @Suppress("DEPRECATION")
    private fun handleShortcutRequest(intent: Intent?) {
        if (intent == null) return
        val prefs = LauncherPrefs(this)
        val repository = AppRepository(this)

        when (intent.action) {
            "android.content.pm.action.CONFIRM_PIN_SHORTCUT" -> {
                val launcherApps = getSystemService(LauncherApps::class.java)
                val request = launcherApps?.getPinItemRequest(intent) ?: return
                if (!request.isValid ||
                    request.requestType != LauncherApps.PinItemRequest.REQUEST_TYPE_SHORTCUT
                ) {
                    return
                }
                val sc = request.shortcutInfo
                request.accept()
                if (sc != null) {
                    val scPkg = sc.`package` ?: return
                    val scId = sc.id ?: return
                    val idKey = "shortcut:$scPkg:$scId"
                    val label = (sc.shortLabel ?: sc.longLabel ?: scPkg).toString().trim()
                    if (label.isNotEmpty()) {
                        val fallbackUri = try {
                            sc.intent?.toUri(Intent.URI_INTENT_SCHEME)
                        } catch (_: Throwable) {
                            null
                        }
                        try {
                            val iconDrawable = launcherApps.getShortcutIconDrawable(
                                sc,
                                resources.displayMetrics.densityDpi
                            )
                            drawableToBitmap(iconDrawable)?.let { bmp ->
                                repository.saveShortcutIconBitmap(idKey, bmp)
                            }
                        } catch (_: Throwable) {
                        }
                        prefs.saveWebShortcut(
                            SavedWebShortcut(
                                idKey = idKey,
                                label = label,
                                shortcutPackage = scPkg,
                                shortcutId = scId,
                                launchUri = fallbackUri
                            )
                        )
                        notifyShortcutAdded(label)
                    }
                }
            }

            "com.android.launcher.action.INSTALL_SHORTCUT" -> {
                val label = intent.getStringExtra(Intent.EXTRA_SHORTCUT_NAME)?.trim().orEmpty()
                val scIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT, Intent::class.java)
                } else {
                    intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT)
                }
                if (label.isNotEmpty() && scIntent != null) {
                    val uri = scIntent.toUri(Intent.URI_INTENT_SCHEME)
                    val idKey = "webapp:${label.lowercase().replace(Regex("[^a-z0-9]"), "_")}_${uri.hashCode()}"
                    val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON, Bitmap::class.java)
                    } else {
                        intent.getParcelableExtra(Intent.EXTRA_SHORTCUT_ICON)
                    }
                    if (bmp != null) {
                        repository.saveShortcutIconBitmap(idKey, bmp)
                    }
                    prefs.saveWebShortcut(
                        SavedWebShortcut(
                            idKey = idKey,
                            label = label,
                            launchUri = uri
                        )
                    )
                    notifyShortcutAdded(label)
                }
            }
        }
    }

    private fun notifyShortcutAdded(label: String) {
        try {
            sendBroadcast(Intent(ACTION_SHORTCUT_ADDED).setPackage(packageName))
        } catch (_: Throwable) {
        }
        try {
            Toast.makeText(this, "Acceso directo añadido: $label", Toast.LENGTH_SHORT).show()
        } catch (_: Throwable) {
        }
    }

    private fun drawableToBitmap(drawable: Drawable?): Bitmap? {
        if (drawable == null) return null
        return try {
            if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                return drawable.bitmap
            }
            val w = drawable.intrinsicWidth.let { if (it > 0) it else 128 }.coerceIn(96, 192)
            val h = drawable.intrinsicHeight.let { if (it > 0) it else 128 }.coerceIn(96, 192)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bmp
        } catch (_: Throwable) {
            null
        }
    }
}
