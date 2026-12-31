package com.senda.launcher.ui

import android.content.Context
import androidx.compose.ui.graphics.Color
import com.senda.launcher.R
import com.senda.launcher.model.WeatherInfo
import kotlin.math.roundToInt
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
    val notifyBefore15: Boolean = false,
    val position: Int = 50,
    val offset: Float = 0.8f
)

enum class AvtMissTimeState {
    MORNING,
    AFTERNOON,
    EVENING,
    SLEEPY,
    ASLEEP
}

fun resolveMissTimeState(hour: Int): AvtMissTimeState = when {
    hour == 22 -> AvtMissTimeState.SLEEPY
    hour >= 23 || hour < 7 -> AvtMissTimeState.ASLEEP
    hour in 7..11 -> AvtMissTimeState.MORNING
    hour in 12..18 -> AvtMissTimeState.AFTERNOON
    else -> AvtMissTimeState.EVENING
}

data class AvtNote(
    val id: String,
    val text: String,
    val updatedAt: String
)

enum class AvtWeatherVibe {
    NEUTRAL,
    SUNNY,
    CLOUDY,
    FOG,
    RAIN,
    STORM,
    SNOW
}

fun classifyWeatherVibe(condition: String?): AvtWeatherVibe {
    val c = condition?.trim()?.lowercase().orEmpty()
    return when {
        c.isEmpty() -> AvtWeatherVibe.NEUTRAL
        "tormenta" in c || "storm" in c || "rayo" in c -> AvtWeatherVibe.STORM
        "nieve" in c || "snow" in c || "aguanieve" in c || "helada" in c -> AvtWeatherVibe.SNOW
        "lluvia" in c || "llovizna" in c || "chubasco" in c || "rain" in c -> AvtWeatherVibe.RAIN
        "niebla" in c || "bruma" in c || "fog" in c -> AvtWeatherVibe.FOG
        "nublado" in c || "nube" in c || "cloud" in c -> AvtWeatherVibe.CLOUDY
        "despejado" in c || "soleado" in c || "sol" in c || "clear" in c -> AvtWeatherVibe.SUNNY
        else -> AvtWeatherVibe.NEUTRAL
    }
}

fun formatMissMinutesWeather(weather: WeatherInfo?, useFahrenheit: Boolean): String {
    if (weather == null) {
        return "Sin clima aún. Activa GPS o ciudad en Ajustes."
    }
    val unit = if (useFahrenheit) "°F" else "°C"
    val conv: (Int) -> Int = { c ->
        if (useFahrenheit) (c * 9.0 / 5.0 + 32.0).roundToInt() else c
    }
    val temp = conv(weather.tempCelsius)
    val feels = weather.feelsLikeCelsius?.let(conv) ?: temp
    val vibeComment = when (classifyWeatherVibe(weather.condition)) {
        AvtWeatherVibe.STORM -> "¡A cubierto! Ni se te ocurra salir."
        AvtWeatherVibe.RAIN -> "Saca paraguas, no seas valiente."
        AvtWeatherVibe.SNOW -> "Helado afuera. Quédate enfocando."
        AvtWeatherVibe.FOG -> "No se ve nada. Igual que tus metas."
        AvtWeatherVibe.CLOUDY -> "Cielo gris, perfecto para trabajar."
        AvtWeatherVibe.SUNNY -> "Buen sol afuera, suelta un rato el cel."
        AvtWeatherVibe.NEUTRAL -> "Clima estable. Sin excusas."
    }
    return "${weather.condition} · $temp$unit (sensación $feels$unit). $vibeComment"
}

data class AvtPrefsState(
    val wallpaper: AvtWallpaper = AvtWallpaper.CORREDOR,
    val wallpaperOpacity: Int = 58,
    val crtEffect: Boolean = true,
    val crtIntensity: Int = 60,
    val showMissMinutes: Boolean = true,
    val monochromeIcons: Boolean = true,
    val previewVectorIcons: Boolean = true,
    val customStatusBar: Boolean = true,
    val showSeconds: Boolean = false,
    val use24Hour: Boolean = true,
    val appsViewMode: String = "grid",
    val completedSessions: Int = 0,
    val totalFocusMinutes: Int = 0,
    val branches: List<AvtBranch> = defaultAvtBranches(),
    val notes: List<AvtNote> = emptyList()
)

fun parseTimeToMinutes(time: String): Int {
    val clean = time.trim()
    val parts = clean.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull()
    val minute = parts.getOrNull(1)?.toIntOrNull()
    if (hour == null || hour !in 0..23) return 12 * 60
    val safeMin = if (minute != null && minute in 0..59) minute else 0
    return hour * 60 + safeMin
}

fun normalizeTimeString(time: String): String {
    val total = parseTimeToMinutes(time)
    val h = (total / 60).toString().padStart(2, '0')
    val m = (total % 60).toString().padStart(2, '0')
    return "$h:$m"
}

fun computeTimelinePosition(time: String): Int {
    val totalMinutes = parseTimeToMinutes(time)
    // Map 06:00 (360) .. 22:00 (1320) across 10..88
    val fraction = ((totalMinutes - 360f) / 960f).coerceIn(0f, 1f)
    return (10f + fraction * 78f).toInt()
}

fun sortBranchesByTime(branches: List<AvtBranch>): List<AvtBranch> {
    return branches
        .sortedWith(compareBy<AvtBranch> { parseTimeToMinutes(it.time) }.thenBy { it.title.lowercase() })
        .mapIndexed { idx, branch ->
            val sign = if (idx % 2 == 0) 1f else -1f
            val amp = if (branch.priority == "alta") 0.88f else 0.76f
            branch.copy(
                time = normalizeTimeString(branch.time),
                position = computeTimelinePosition(branch.time),
                offset = sign * amp
            )
        }
}

fun defaultAvtBranches(): List<AvtBranch> = sortBranchesByTime(
    listOf(
        AvtBranch("br_1", "Revisar mensajes", "09:30", "alta", false),
        AvtBranch("br_2", "Bloque de enfoque", "12:00", "media", false),
        AvtBranch("br_3", "Cierre del día", "19:00", "media", false)
    )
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
                                notifyBefore15 = b.optBoolean("notifyBefore15", false),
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
                crtIntensity = obj.optInt("crtIntensity", 60).coerceIn(10, 100),
                showMissMinutes = obj.optBoolean("showMissMinutes", true),
                monochromeIcons = obj.optBoolean("monochromeIcons", true),
                previewVectorIcons = obj.optBoolean("previewVectorIcons", true),
                customStatusBar = obj.optBoolean("customStatusBar", true),
                showSeconds = obj.optBoolean("showSeconds", false),
                use24Hour = obj.optBoolean("use24Hour", true),
                appsViewMode = obj.optString("appsViewMode", "grid"),
                completedSessions = obj.optInt("completedSessions", 0),
                totalFocusMinutes = obj.optInt("totalFocusMinutes", 0),
                branches = sortBranchesByTime(branches),
                notes = notes
            )
        } catch (_: Throwable) {
            AvtPrefsState()
        }
    }

    fun save(context: Context, state: AvtPrefsState) {
        try {
            val orderedBranches = sortBranchesByTime(state.branches)
            val branchesArr = JSONArray()
            orderedBranches.forEach { b ->
                branchesArr.put(
                    JSONObject()
                        .put("id", b.id)
                        .put("title", b.title)
                        .put("time", b.time)
                        .put("priority", b.priority)
                        .put("completed", b.completed)
                        .put("notifyBefore15", b.notifyBefore15)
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
                .put("crtIntensity", state.crtIntensity)
                .put("showMissMinutes", state.showMissMinutes)
                .put("monochromeIcons", state.monochromeIcons)
                .put("previewVectorIcons", state.previewVectorIcons)
                .put("customStatusBar", state.customStatusBar)
                .put("showSeconds", state.showSeconds)
                .put("use24Hour", state.use24Hour)
                .put("appsViewMode", state.appsViewMode)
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
    "Otra vez desbloqueando el cel... qué sorpresa.",
    "¿En serio necesitas scrollear otra vez, cariño?",
    "Tu tiempo vale oro. Y aquí estás, mirándome.",
    "Sí, claro, «solo cinco minutos». Te creo.",
    "Tus divergencias no se van a arreglar solas.",
    "Si pudiera podar tus distracciones, ya lo habría hecho.",
    "Brillante uso de tus minutos. De verdad.",
    "¿No tenías algo útil que hacer fuera de la pantalla?",
    "Vigilo el reloj por ti. Y no estoy impresionada.",
    "Deja el teléfono un rato, antes de que te reinicie el día."
)

private val MISS_MORNING_QUOTES = listOf(
    "Buenos días... ¿ya procrastinando tan temprano?",
    "Arranca la jornada, cariño. El café solo no alcanza.",
    "Primer vistazo al cel del día... qué original.",
    "Tus divergencias mañaneras te están mirando.",
    "Antes de perder la mañana, haz una cosa útil."
)

private val MISS_AFTERNOON_QUOTES = listOf(
    "Media jornada y todavía scrolleando... fascinante.",
    "¿Pausa de «cinco minutos» otra vez? Te vigilo.",
    "La tarde vuela cuando miras la pantalla sin rumbo.",
    "Tu yo del futuro te va a regañar por esto.",
    "Suelta el teléfono un rato y termina esa pendiente."
)

private val MISS_EVENING_QUOTES = listOf(
    "Ya cae la noche. Hora de ir cerrando el día.",
    "¿Sigues revisando apps? No hay nada nuevo ahí.",
    "Las últimas horas son para descansar, no para scrollear.",
    "Cierra las tareas que queden y apaga el ruido."
)

private val MISS_SLEEPY_QUOTES = listOf(
    "Pasan las 22... me está pesando el minutero.",
    "*Bostezo*... ya deberías ir soltando el cel.",
    "A esta hora ni yo puedo mantener los ojos abiertos.",
    "Un rato más y me apago hasta mañana.",
    "Deja de mirar la pantalla antes de que me quede dormida."
)

private val MISS_ASLEEP_QUOTES = listOf(
    "Zzz... ¡hey! Estaba durmiendo. Vuelve a la cama.",
    "Mmmh... ¿qué haces despierto a esta hora?",
    "A dormir, cariño. Ya te hablo mañana temprano.",
    "*Bostezo largo*... incluso la AVT cierra a las 23."
)

fun getMissMinutesQuoteForHour(hour: Int, index: Int): String {
    val pool = when (resolveMissTimeState(hour)) {
        AvtMissTimeState.MORNING -> MISS_MORNING_QUOTES + MISS_MINUTES_QUOTES.take(3)
        AvtMissTimeState.AFTERNOON -> MISS_AFTERNOON_QUOTES + MISS_MINUTES_QUOTES.drop(3).take(3)
        AvtMissTimeState.EVENING -> MISS_EVENING_QUOTES + MISS_MINUTES_QUOTES.takeLast(3)
        AvtMissTimeState.SLEEPY -> MISS_SLEEPY_QUOTES
        AvtMissTimeState.ASLEEP -> MISS_ASLEEP_QUOTES
    }
    return pool[index % pool.size]
}

fun isNewYearCelebration(cal: java.util.Calendar): Boolean {
    return cal.get(java.util.Calendar.MONTH) == java.util.Calendar.JANUARY &&
        cal.get(java.util.Calendar.DAY_OF_MONTH) == 1 &&
        cal.get(java.util.Calendar.HOUR_OF_DAY) == 0 &&
        cal.get(java.util.Calendar.MINUTE) < 15
}

fun getNewYearQuote(year: Int, index: Int): String {
    val pool = listOf(
        "¡Feliz Año Nuevo $year! Que esta nueva línea temporal sea épica.",
        "¡Brindemos por $year! Ni la AVT podría podar este festejo.",
        "¡Bienvenido $year! Cero divergencias malas, puro éxito este año.",
        "¡Feliz $year, cariño! Esta noche hasta yo dejo de regañarte.",
        "¡Chispas, confeti y $year! A cumplir tus metas en esta nueva rama."
    )
    return pool[index % pool.size]
}
