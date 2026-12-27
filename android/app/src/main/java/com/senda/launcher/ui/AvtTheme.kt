package com.senda.launcher.ui

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.senda.launcher.R
import org.json.JSONArray
import org.json.JSONObject

object AvtColors {
    val Background = Color(0xFF120D08)
    val Surface = Color(0xFF18120B)
    val SurfaceSolid = Color(0xFF1B130B)
    val SurfaceElevated = Color(0xFF231910)
    val SurfaceChip = Color(0xFF2A1F14)
    val NavBar = Color(0xF5140E09)
    val Amber = Color(0xFFE88528)
    val AmberBright = Color(0xFFF4A340)
    val AmberHover = Color(0xFFFFD694)
    val Cream = Color(0xFFF5DFBC)
    val Gold = Color(0xFFC9A25E)
    val Muted = Color(0xFFA6875D)
    val Placeholder = Color(0xFF8E7350)
    val Border = Color(0x38DAAF72)
    val BorderAmber = Color(0x4DE88528)
    val BorderAmberStrong = Color(0x8CE88528)
    val Alert = Color(0xFFD95335)
    val AlertText = Color(0xFFFF9E88)
    val EspressoInk = Color(0xFF241509)
}

enum class AvtTab(val label: String) {
    INICIO("Inicio"),
    APPS("Apps"),
    LINEA("Línea"),
    ENFOQUE("Enfoque"),
    AJUSTES("Ajustes")
}

enum class AvtWallpaper(val id: String, val label: String, val drawableRes: Int?) {
    CORREDOR("corridor", "Corredor", R.drawable.bg_avt_corridor),
    RELOJERIA("clockwork", "Relojería", R.drawable.bg_avt_clockwork),
    ESCRITORIO("desk", "Escritorio", R.drawable.bg_avt_desk),
    NINGUNO("none", "Oscuro", null);

    companion object {
        fun fromId(id: String): AvtWallpaper =
            entries.firstOrNull { it.id == id } ?: CORREDOR
    }
}

data class AvtBranch(
    val id: String,
    val title: String,
    val time: String,
    val priority: String = "media",
    val completed: Boolean = false,
    val position: Int = 50,
    val offset: Float = 0.8f
)

data class AvtNote(
    val id: String,
    val text: String,
    val updatedAt: String
)

data class AvtPrefsState(
    val wallpaper: AvtWallpaper = AvtWallpaper.CORREDOR,
    val wallpaperOpacity: Int = 58,
    val crtEffect: Boolean = true,
    val showMissMinutes: Boolean = true,
    val monochromeIcons: Boolean = true,
    val showSeconds: Boolean = false,
    val use24Hour: Boolean = true,
    val completedSessions: Int = 0,
    val totalFocusMinutes: Int = 0,
    val branches: List<AvtBranch> = defaultAvtBranches(),
    val notes: List<AvtNote> = emptyList()
)

fun defaultAvtBranches(): List<AvtBranch> = listOf(
    AvtBranch("br_1", "Revisar mensajes", "09:30", "alta", false, 24, 0.9f),
    AvtBranch("br_2", "Bloque de enfoque", "12:00", "media", false, 52, -0.78f),
    AvtBranch("br_3", "Cierre del día", "19:00", "media", false, 78, 0.72f)
)

object AvtStore {
    private const val PREFS_NAME = "senda_avt_ui_v1"
    private const val KEY_STATE = "state_json"

    fun load(context: Context): AvtPrefsState {
        return try {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_STATE, null) ?: return AvtPrefsState()
            val obj = JSONObject(raw)
            val branchesArr = obj.optJSONArray("branches")
            val branches = if (branchesArr != null) {
                buildList {
                    for (i in 0 until branchesArr.length()) {
                        val b = branchesArr.optJSONObject(i) ?: continue
                        add(
                            AvtBranch(
                                id = b.optString("id", "br_$i"),
                                title = b.optString("title", "Evento"),
                                time = b.optString("time", "12:00"),
                                priority = b.optString("priority", "media"),
                                completed = b.optBoolean("completed", false),
                                position = b.optInt("position", 50),
                                offset = b.optDouble("offset", 0.8).toFloat()
                            )
                        )
                    }
                }
            } else {
                defaultAvtBranches()
            }
            val notesArr = obj.optJSONArray("notes")
            val notes = if (notesArr != null) {
                buildList {
                    for (i in 0 until notesArr.length()) {
                        val n = notesArr.optJSONObject(i) ?: continue
                        add(
                            AvtNote(
                                id = n.optString("id", "note_$i"),
                                text = n.optString("text", ""),
                                updatedAt = n.optString("updatedAt", "")
                            )
                        )
                    }
                }
            } else {
                emptyList()
            }
            AvtPrefsState(
                wallpaper = AvtWallpaper.fromId(obj.optString("wallpaper", "corridor")),
                wallpaperOpacity = obj.optInt("wallpaperOpacity", 58).coerceIn(15, 100),
                crtEffect = obj.optBoolean("crtEffect", true),
                showMissMinutes = obj.optBoolean("showMissMinutes", true),
                monochromeIcons = obj.optBoolean("monochromeIcons", true),
                showSeconds = obj.optBoolean("showSeconds", false),
                use24Hour = obj.optBoolean("use24Hour", true),
                completedSessions = obj.optInt("completedSessions", 0),
                totalFocusMinutes = obj.optInt("totalFocusMinutes", 0),
                branches = branches,
                notes = notes
            )
        } catch (_: Throwable) {
            AvtPrefsState()
        }
    }

    fun save(context: Context, state: AvtPrefsState) {
        try {
            val branchesArr = JSONArray()
            state.branches.forEach { b ->
                branchesArr.put(
                    JSONObject()
                        .put("id", b.id)
                        .put("title", b.title)
                        .put("time", b.time)
                        .put("priority", b.priority)
                        .put("completed", b.completed)
                        .put("position", b.position)
                        .put("offset", b.offset.toDouble())
                )
            }
            val notesArr = JSONArray()
            state.notes.forEach { n ->
                notesArr.put(
                    JSONObject()
                        .put("id", n.id)
                        .put("text", n.text)
                        .put("updatedAt", n.updatedAt)
                )
            }
            val obj = JSONObject()
                .put("wallpaper", state.wallpaper.id)
                .put("wallpaperOpacity", state.wallpaperOpacity)
                .put("crtEffect", state.crtEffect)
                .put("showMissMinutes", state.showMissMinutes)
                .put("monochromeIcons", state.monochromeIcons)
                .put("showSeconds", state.showSeconds)
                .put("use24Hour", state.use24Hour)
                .put("completedSessions", state.completedSessions)
                .put("totalFocusMinutes", state.totalFocusMinutes)
                .put("branches", branchesArr)
                .put("notes", notesArr)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_STATE, obj.toString())
                .apply()
        } catch (_: Throwable) {
        }
    }
}

val MISS_MINUTES_QUOTES = listOf(
    "¡Hola, cariño!",
    "Todo en orden en la AVT.",
    "¡Por todos los tiempos!",
    "Mantén la Senda despejada.",
    "Cero variantes fuera de control."
)
