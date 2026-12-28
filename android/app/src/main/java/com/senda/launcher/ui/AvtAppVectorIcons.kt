package com.senda.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.senda.launcher.model.AppCategory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class AvtAppIconKey {
    PHONE,
    MESSAGE,
    GLOBE,
    CAMERA,
    MAIL,
    CALENDAR,
    MAP,
    MUSIC,
    GALLERY,
    NOTES,
    FILES,
    CLOCK,
    DOCS,
    CODE,
    PALETTE,
    VIDEO,
    COMPASS,
    TASKS,
    TERMINAL,
    BOOKMARK,
    CLOUD,
    CPU,
    SETTINGS
}

fun resolveAvtIconKey(
    packageName: String,
    label: String?,
    category: AppCategory?
): AvtAppIconKey? {
    val key = "${packageName.lowercase()} ${label.orEmpty().lowercase()}"
    return when {
        anyOf(key, "dialer", "telecom", "phone", "teléfono", "telefono", "llamada") -> AvtAppIconKey.PHONE
        anyOf(key, "whatsapp", "telegram", "signal", "messenger", "sms", "mms", "mensaj", "message", "discord", "chat", "viber") -> AvtAppIconKey.MESSAGE
        anyOf(key, "gmail", "outlook", "yahoo", "protonmail", "email", "correo", "mail", "spark", "thunderbird") -> AvtAppIconKey.MAIL
        anyOf(key, "camera", "cámara", "camara", "gcam", "opencamera") -> AvtAppIconKey.CAMERA
        anyOf(key, "photos", "fotos", "gallery", "galería", "galeria", "album", "álbum") -> AvtAppIconKey.GALLERY
        anyOf(key, "calendar", "calendario", "agenda", "ical") -> AvtAppIconKey.CALENDAR
        anyOf(key, "maps", "mapas", "waze", "osmand", "moovit", "uber", "cabify", "didi") -> AvtAppIconKey.MAP
        anyOf(key, "spotify", "music", "música", "musica", "deezer", "tidal", "soundcloud", "podcast", "radio", "audio") -> AvtAppIconKey.MUSIC
        anyOf(key, "youtube", "netflix", "twitch", "vlc", "primevideo", "disney", "max", "video", "vídeo", "pelis", "cine", "tiktok") -> AvtAppIconKey.VIDEO
        anyOf(key, "keep", "note", "nota", "notion", "obsidian", "joplin", "evernote", "libro", "book", "kindle", "reader", "lectura") -> AvtAppIconKey.NOTES
        anyOf(key, "chrome", "brave", "firefox", "edge", "opera", "duckduckgo", "vivaldi", "safari", "browser", "navegador", "internet", "via") -> AvtAppIconKey.GLOBE
        anyOf(key, "clock", "reloj", "alarm", "alarma", "timer", "temporizador", "cronómetro", "cronometro") -> AvtAppIconKey.CLOCK
        anyOf(key, "files", "archivo", "explorer", "solidexplorer", "mixplorer", "zarchiver", "descargas", "download", "folder", "carpeta") -> AvtAppIconKey.FILES
        anyOf(key, "drive", "dropbox", "onedrive", "mega", "cloud", "nube", "nextcloud", "box") -> AvtAppIconKey.CLOUD
        anyOf(key, "docs", "word", "sheets", "excel", "pdf", "office", "writer", "libreoffice", "acrobat", "documento") -> AvtAppIconKey.DOCS
        anyOf(key, "termux", "terminal", "ssh", "juicessh", "console", "consola", "shell") -> AvtAppIconKey.TERMINAL
        anyOf(key, "github", "gitlab", "code", "código", "codigo", "acode", "android", "dev") -> AvtAppIconKey.CODE
        anyOf(key, "canva", "figma", "snapseed", "lightroom", "photoshop", "sketch", "draw", "diseño", "paint", "editor") -> AvtAppIconKey.PALETTE
        anyOf(key, "todo", "task", "tarea", "ticktick", "habit", "hábito", "checklist", "recordatorio") -> AvtAppIconKey.TASKS
        anyOf(key, "settings", "ajuste", "configuración", "configuracion", "preferencia") -> AvtAppIconKey.SETTINGS
        anyOf(key, "wallet", "mercado", "bank", "banco", "paypal", "wise", "revolut", "brubank", "uala", "ualá", "naranja", "finance", "finanza") -> AvtAppIconKey.BOOKMARK
        anyOf(key, "compass", "brújula", "brujula", "viaje", "flight", "vuelo", "airbnb", "booking", "trip") -> AvtAppIconKey.COMPASS
        category == AppCategory.COMUNICACION -> AvtAppIconKey.MESSAGE
        category == AppCategory.PRODUCTIVIDAD -> AvtAppIconKey.TASKS
        category == AppCategory.FINANZAS -> AvtAppIconKey.BOOKMARK
        category == AppCategory.MULTIMEDIA -> AvtAppIconKey.MUSIC
        category == AppCategory.VIAJES -> AvtAppIconKey.COMPASS
        category == AppCategory.SALUD -> AvtAppIconKey.CLOCK
        category == AppCategory.UTILIDADES -> AvtAppIconKey.FILES
        category == AppCategory.SISTEMA -> AvtAppIconKey.CPU
        else -> null
    }
}

private fun anyOf(text: String, vararg tokens: String): Boolean =
    tokens.any { it in text }

@Composable
fun AvtPreviewVectorIcon(
    key: AvtAppIconKey,
    tint: Color,
    size: Dp = 24.dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.082f
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (key) {
            AvtAppIconKey.PHONE -> {
                val p = Path().apply {
                    moveTo(w * 0.25f, h * 0.18f)
                    lineTo(w * 0.40f, h * 0.18f)
                    lineTo(w * 0.46f, h * 0.36f)
                    lineTo(w * 0.36f, h * 0.44f)
                    cubicTo(w * 0.42f, h * 0.56f, w * 0.48f, h * 0.62f, w * 0.58f, h * 0.66f)
                    lineTo(w * 0.66f, h * 0.56f)
                    lineTo(w * 0.82f, h * 0.62f)
                    lineTo(w * 0.82f, h * 0.78f)
                    cubicTo(w * 0.62f, h * 0.88f, w * 0.14f, h * 0.56f, w * 0.25f, h * 0.18f)
                    close()
                }
                drawPath(p, tint, style = stroke)
            }
            AvtAppIconKey.MESSAGE -> {
                val p = Path().apply {
                    moveTo(w * 0.16f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.66f)
                    lineTo(w * 0.42f, h * 0.66f)
                    lineTo(w * 0.22f, h * 0.82f)
                    lineTo(w * 0.22f, h * 0.66f)
                    lineTo(w * 0.16f, h * 0.66f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawLine(tint, Offset(w * 0.32f, h * 0.39f), Offset(w * 0.68f, h * 0.39f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.32f, h * 0.52f), Offset(w * 0.56f, h * 0.52f), sw, StrokeCap.Round)
            }
            AvtAppIconKey.GLOBE -> {
                val c = Offset(w / 2f, h / 2f)
                val r = w * 0.36f
                drawCircle(tint, r, c, style = stroke)
                drawLine(tint, Offset(c.x - r, c.y), Offset(c.x + r, c.y), sw * 0.9f, StrokeCap.Round)
                drawOval(tint, Offset(w * 0.33f, h * 0.14f), Size(w * 0.34f, h * 0.72f), style = Stroke(sw * 0.9f))
            }
            AvtAppIconKey.CAMERA -> {
                val body = Path().apply {
                    moveTo(w * 0.14f, h * 0.32f)
                    lineTo(w * 0.30f, h * 0.32f)
                    lineTo(w * 0.38f, h * 0.20f)
                    lineTo(w * 0.62f, h * 0.20f)
                    lineTo(w * 0.70f, h * 0.32f)
                    lineTo(w * 0.86f, h * 0.32f)
                    lineTo(w * 0.86f, h * 0.78f)
                    lineTo(w * 0.14f, h * 0.78f)
                    close()
                }
                drawPath(body, tint, style = stroke)
                drawCircle(tint, w * 0.14f, Offset(w * 0.50f, h * 0.55f), style = stroke)
            }
            AvtAppIconKey.MAIL -> {
                drawRoundRect(tint, Offset(w * 0.13f, h * 0.22f), Size(w * 0.74f, h * 0.56f), CornerRadius(w * 0.08f, w * 0.08f), stroke)
                val flap = Path().apply {
                    moveTo(w * 0.15f, h * 0.26f)
                    lineTo(w * 0.50f, h * 0.54f)
                    lineTo(w * 0.85f, h * 0.26f)
                }
                drawPath(flap, tint, style = stroke)
            }
            AvtAppIconKey.CALENDAR -> {
                drawRoundRect(tint, Offset(w * 0.15f, h * 0.22f), Size(w * 0.70f, h * 0.62f), CornerRadius(w * 0.08f, w * 0.08f), stroke)
                drawLine(tint, Offset(w * 0.15f, h * 0.42f), Offset(w * 0.85f, h * 0.42f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.34f, h * 0.13f), Offset(w * 0.34f, h * 0.28f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.66f, h * 0.13f), Offset(w * 0.66f, h * 0.28f), sw, StrokeCap.Round)
            }
            AvtAppIconKey.MAP -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.24f)
                    lineTo(w * 0.38f, h * 0.16f)
                    lineTo(w * 0.62f, h * 0.26f)
                    lineTo(w * 0.86f, h * 0.18f)
                    lineTo(w * 0.86f, h * 0.76f)
                    lineTo(w * 0.62f, h * 0.84f)
                    lineTo(w * 0.38f, h * 0.74f)
                    lineTo(w * 0.14f, h * 0.82f)
                    close()
                }
                drawPath(p, tint, style = stroke)
                drawLine(tint, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.38f, h * 0.74f), sw * 0.85f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.62f, h * 0.26f), Offset(w * 0.62f, h * 0.84f), sw * 0.85f, StrokeCap.Round)
            }
            AvtAppIconKey.MUSIC -> {
                val stem = Path().apply {
                    moveTo(w * 0.40f, h * 0.70f)
                    lineTo(w * 0.40f, h * 0.24f)
                    lineTo(w * 0.78f, h * 0.16f)
                    lineTo(w * 0.78f, h * 0.62f)
                }
                drawPath(stem, tint, style = stroke)
                drawCircle(tint, w * 0.10f, Offset(w * 0.30f, h * 0.72f), style = stroke)
                drawCircle(tint, w * 0.10f, Offset(w * 0.68f, h * 0.64f), style = stroke)
            }
            AvtAppIconKey.GALLERY -> {
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.68f), CornerRadius(w * 0.08f, w * 0.08f), stroke)
                drawCircle(tint, w * 0.07f, Offset(w * 0.34f, h * 0.36f), style = stroke)
                val hills = Path().apply {
                    moveTo(w * 0.18f, h * 0.76f)
                    lineTo(w * 0.46f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.64f)
                    lineTo(w * 0.74f, h * 0.54f)
                    lineTo(w * 0.84f, h * 0.66f)
                }
                drawPath(hills, tint, style = stroke)
            }
            AvtAppIconKey.NOTES -> {
                val book = Path().apply {
                    moveTo(w * 0.14f, h * 0.22f)
                    lineTo(w * 0.42f, h * 0.22f)
                    cubicTo(w * 0.48f, h * 0.22f, w * 0.50f, h * 0.28f, w * 0.50f, h * 0.32f)
                    lineTo(w * 0.50f, h * 0.80f)
                    cubicTo(w * 0.46f, h * 0.74f, w * 0.40f, h * 0.74f, w * 0.14f, h * 0.74f)
                    close()
                    moveTo(w * 0.86f, h * 0.22f)
                    lineTo(w * 0.58f, h * 0.22f)
                    cubicTo(w * 0.52f, h * 0.22f, w * 0.50f, h * 0.28f, w * 0.50f, h * 0.32f)
                    lineTo(w * 0.50f, h * 0.80f)
                    cubicTo(w * 0.54f, h * 0.74f, w * 0.60f, h * 0.74f, w * 0.86f, h * 0.74f)
                    close()
                }
                drawPath(book, tint, style = stroke)
            }
            AvtAppIconKey.FILES -> {
                val folder = Path().apply {
                    moveTo(w * 0.14f, h * 0.24f)
                    lineTo(w * 0.40f, h * 0.24f)
                    lineTo(w * 0.48f, h * 0.34f)
                    lineTo(w * 0.86f, h * 0.34f)
                    lineTo(w * 0.86f, h * 0.78f)
                    lineTo(w * 0.14f, h * 0.78f)
                    close()
                }
                drawPath(folder, tint, style = stroke)
            }
            AvtAppIconKey.CLOCK -> {
                drawCircle(tint, w * 0.36f, Offset(w / 2f, h / 2f), style = stroke)
                drawLine(tint, Offset(w / 2f, h / 2f), Offset(w / 2f, h * 0.28f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w / 2f, h / 2f), Offset(w * 0.66f, h * 0.58f), sw, StrokeCap.Round)
            }
            AvtAppIconKey.DOCS -> {
                val doc = Path().apply {
                    moveTo(w * 0.24f, h * 0.14f)
                    lineTo(w * 0.60f, h * 0.14f)
                    lineTo(w * 0.78f, h * 0.32f)
                    lineTo(w * 0.78f, h * 0.86f)
                    lineTo(w * 0.24f, h * 0.86f)
                    close()
                }
                drawPath(doc, tint, style = stroke)
                drawLine(tint, Offset(w * 0.36f, h * 0.48f), Offset(w * 0.66f, h * 0.48f), sw * 0.9f, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.36f, h * 0.64f), Offset(w * 0.66f, h * 0.64f), sw * 0.9f, StrokeCap.Round)
            }
            AvtAppIconKey.CODE -> {
                val left = Path().apply {
                    moveTo(w * 0.34f, h * 0.30f)
                    lineTo(w * 0.14f, h * 0.50f)
                    lineTo(w * 0.34f, h * 0.70f)
                }
                val right = Path().apply {
                    moveTo(w * 0.66f, h * 0.30f)
                    lineTo(w * 0.86f, h * 0.50f)
                    lineTo(w * 0.66f, h * 0.70f)
                }
                drawPath(left, tint, style = stroke)
                drawPath(right, tint, style = stroke)
                drawLine(tint, Offset(w * 0.56f, h * 0.24f), Offset(w * 0.44f, h * 0.76f), sw * 0.9f, StrokeCap.Round)
            }
            AvtAppIconKey.PALETTE -> {
                drawCircle(tint, w * 0.36f, Offset(w / 2f, h / 2f), style = stroke)
                drawCircle(tint, w * 0.055f, Offset(w * 0.38f, h * 0.36f))
                drawCircle(tint, w * 0.055f, Offset(w * 0.56f, h * 0.32f))
                drawCircle(tint, w * 0.055f, Offset(w * 0.34f, h * 0.56f))
                drawCircle(tint, w * 0.055f, Offset(w * 0.64f, h * 0.52f))
            }
            AvtAppIconKey.VIDEO -> {
                drawRoundRect(tint, Offset(w * 0.12f, h * 0.28f), Size(w * 0.54f, h * 0.44f), CornerRadius(w * 0.07f, w * 0.07f), stroke)
                val lens = Path().apply {
                    moveTo(w * 0.66f, h * 0.44f)
                    lineTo(w * 0.88f, h * 0.30f)
                    lineTo(w * 0.88f, h * 0.70f)
                    lineTo(w * 0.66f, h * 0.56f)
                }
                drawPath(lens, tint, style = stroke)
            }
            AvtAppIconKey.COMPASS -> {
                drawCircle(tint, w * 0.36f, Offset(w / 2f, h / 2f), style = stroke)
                val needle = Path().apply {
                    moveTo(w * 0.64f, h * 0.36f)
                    lineTo(w * 0.54f, h * 0.54f)
                    lineTo(w * 0.36f, h * 0.64f)
                    lineTo(w * 0.46f, h * 0.46f)
                    close()
                }
                drawPath(needle, tint, style = stroke)
            }
            AvtAppIconKey.TASKS -> {
                drawRoundRect(tint, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), CornerRadius(w * 0.10f, w * 0.10f), stroke)
                val tick = Path().apply {
                    moveTo(w * 0.32f, h * 0.52f)
                    lineTo(w * 0.45f, h * 0.66f)
                    lineTo(w * 0.70f, h * 0.36f)
                }
                drawPath(tick, tint, style = stroke)
            }
            AvtAppIconKey.TERMINAL -> {
                val chev = Path().apply {
                    moveTo(w * 0.18f, h * 0.30f)
                    lineTo(w * 0.42f, h * 0.52f)
                    lineTo(w * 0.18f, h * 0.72f)
                }
                drawPath(chev, tint, style = stroke)
                drawLine(tint, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.84f, h * 0.72f), sw, StrokeCap.Round)
            }
            AvtAppIconKey.BOOKMARK -> {
                val bm = Path().apply {
                    moveTo(w * 0.24f, h * 0.16f)
                    lineTo(w * 0.76f, h * 0.16f)
                    lineTo(w * 0.76f, h * 0.84f)
                    lineTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.24f, h * 0.84f)
                    close()
                }
                drawPath(bm, tint, style = stroke)
            }
            AvtAppIconKey.CLOUD -> {
                val cl = Path().apply {
                    moveTo(w * 0.28f, h * 0.70f)
                    cubicTo(w * 0.12f, h * 0.70f, w * 0.12f, h * 0.44f, w * 0.28f, h * 0.42f)
                    cubicTo(w * 0.32f, h * 0.24f, w * 0.56f, h * 0.22f, w * 0.64f, h * 0.38f)
                    cubicTo(w * 0.86f, h * 0.36f, w * 0.90f, h * 0.70f, w * 0.72f, h * 0.70f)
                    close()
                }
                drawPath(cl, tint, style = stroke)
            }
            AvtAppIconKey.CPU -> {
                drawRoundRect(tint, Offset(w * 0.26f, h * 0.26f), Size(w * 0.48f, h * 0.48f), CornerRadius(w * 0.06f, w * 0.06f), stroke)
                drawRect(tint, Offset(w * 0.39f, h * 0.39f), Size(w * 0.22f, h * 0.22f), style = Stroke(sw * 0.85f))
                listOf(0.38f, 0.62f).forEach { p ->
                    drawLine(tint, Offset(w * p, h * 0.13f), Offset(w * p, h * 0.26f), sw * 0.85f, StrokeCap.Round)
                    drawLine(tint, Offset(w * p, h * 0.74f), Offset(w * p, h * 0.87f), sw * 0.85f, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.13f, h * p), Offset(w * 0.26f, h * p), sw * 0.85f, StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.74f, h * p), Offset(w * 0.87f, h * p), sw * 0.85f, StrokeCap.Round)
                }
            }
            AvtAppIconKey.SETTINGS -> {
                val c = Offset(w / 2f, h / 2f)
                drawCircle(tint, w * 0.15f, c, style = stroke)
                drawCircle(tint, w * 0.29f, c, style = stroke)
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    drawLine(
                        tint,
                        Offset(c.x + (w * 0.29f * cos(a)).toFloat(), c.y + (w * 0.29f * sin(a)).toFloat()),
                        Offset(c.x + (w * 0.41f * cos(a)).toFloat(), c.y + (w * 0.41f * sin(a)).toFloat()),
                        sw,
                        StrokeCap.Round
                    )
                }
            }
        }
    }
}
