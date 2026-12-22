package com.sailxx.fitter.data

import androidx.core.content.edit
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import com.sailxx.fitter.notify.Reminders
import com.sailxx.fitter.widget.SyncWorker
import com.sailxx.fitter.widget.updateFitterWidgets
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

/** Что видит приложение: вошли ли, последние данные с сервера и когда они пришли. */
data class AppState(
    val loggedIn: Boolean,
    val summary: Summary?,
    val day: Day?,
    val updatedAt: Long,
    val error: String? = null,
)

/**
 * Единственный источник данных для приложения и виджетов.
 * Сервер — главный: здесь только копия последнего ответа, чтобы виджеты и экран открывались сразу, без сети.
 * Кэш лежит во внутренней памяти, ключ доступа зашифрован ключом из Android Keystore.
 */
object FitterRepository {
    private const val PREFS = "fitter"
    private const val TAG = "Fitter"
    private val lock = Mutex()
    private const val RECONNECT_REFRESH_WINDOW_MS = 2_000L
    @Volatile private var lastSuccessfulRefresh: Long? = null
    private val _state = MutableStateFlow(AppState(false, null, null, 0))
    val state: StateFlow<AppState> get() = _state

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun token(context: Context): String? = SessionToken.get(prefs(context))

    /** Прочитать сохранённое без сети: для первого кадра приложения и для виджетов. */
    fun load(context: Context): AppState {
        val p = prefs(context)
        val loggedIn = token(context) != null
        val s = if (!loggedIn) AppState(false, null, null, 0) else AppState(
            loggedIn = true,
            summary = p.getString("summary", null)?.let { runCatching { Summary.parse(JSONObject(it)) }.getOrNull() },
            day = p.getString("day", null)?.let { runCatching { Day.parse(JSONObject(it)) }.getOrNull() },
            updatedAt = p.getLong("updatedAt", 0),
        )
        _state.value = s.copy(error = _state.value.error)
        return s
    }

    /** Название телефона для списка входов: «Google Pixel 8». */
    fun deviceName(): String {
        val m = Build.MODEL.orEmpty()
        val b = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        return if (m.startsWith(b, ignoreCase = true)) m else "$b $m".trim()
    }

    suspend fun saveLogin(context: Context, token: String) {
        lock.withLock {
            SessionToken.save(prefs(context), token)
            lastSuccessfulRefresh = null
            WorkoutStore.reset()
            _state.value = AppState(true, null, null, 0)
        }
        load(context)
        SyncWorker.schedule(context)
        refresh(context)
    }

    /** Подтянуть сводку и дневник за сегодня и перерисовать виджеты. Возвращает false, если сети нет. */
    suspend fun refresh(context: Context, reuseRecent: Boolean = false): Boolean = lock.withLock {
        val token = token(context) ?: return@withLock false
        val last = lastSuccessfulRefresh
        if (reuseRecent && last != null && SystemClock.elapsedRealtime() - last < RECONNECT_REFRESH_WINDOW_MS) {
            return@withLock true
        }
        try {
            val (w, d) = Api.dashboard(token)
            if (token(context) != token) return@withLock false
            Lang.fromServer(context, w.optString("lang"))
            prefs(context).edit {
                putString("summary", w.toString())
                putString("day", d.toString())
                putLong("updatedAt", System.currentTimeMillis())
            }
            _state.value = _state.value.copy(error = null)
            lastSuccessfulRefresh = SystemClock.elapsedRealtime()
            true
        } catch (e: UnauthorizedException) {
            if (token(context) == token) clear(context)
            false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "refresh failed", e)
            _state.value = _state.value.copy(error = tr("Нет связи с сервером", "Can't reach the server"))
            false
        } finally {
            load(context)
            updateFitterWidgets(context)
            // Таблетки и вход могли измениться — пересчитываем будильники напоминаний
            Reminders.schedule(context)
        }
    }

    private val waterLock = Mutex()
    private val pillLock = Mutex()

    /** Показываем результат только после подтверждения сервером. */
    suspend fun addWater(context: Context, delta: Int): Boolean = waterLock.withLock {
        val session = token(context) ?: return@withLock false
        val date = load(context).summary?.date ?: return@withLock false
        try {
            Api.water(session, date, delta)
            if (token(context) != session) return@withLock false
            refresh(context)
        } catch (e: UnauthorizedException) {
            clearIfSession(context, session)
            false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "water failed", e)
            _state.value = _state.value.copy(error = tr("Не удалось подтвердить запись воды. Проверь связь и обнови данные", "Couldn't confirm the water entry. Check your connection and refresh"))
            false
        }
    }

    /** Данные из живой синхронизации: сохраняем как ответ /api/widget и /api/day и перерисовываем всё. */
    suspend fun applyLive(context: Context, session: String, widget: JSONObject, day: JSONObject) = lock.withLock {
        if (token(context) != session) return@withLock
        val before = _state.value
        val previousLang = Lang.code
        Lang.fromServer(context, widget.optString("lang"))
        prefs(context).edit {
            putString("summary", widget.toString())
            putString("day", day.toString())
            putLong("updatedAt", System.currentTimeMillis())
        }
        _state.value = _state.value.copy(error = null)
        val current = load(context)
        val languageChanged = previousLang != Lang.code
        if (languageChanged || before.summary != current.summary || before.day != current.day) {
            updateFitterWidgets(context)
        }
        if (languageChanged || before.day?.date != current.day?.date || before.day?.pills != current.day?.pills) {
            Reminders.schedule(context)
        }
    }

    /** Сегодняшняя дата по часовому поясу из анкеты: её знает сервер, иначе — дата телефона. */
    fun today(context: Context): String = _state.value.summary?.date ?: load(context).summary?.date ?: java.time.LocalDate.now().toString()

    /** Отметка подтверждается сервером до обновления локального состояния. */
    suspend fun markPill(context: Context, id: String, time: String, s: String): Boolean = pillLock.withLock {
        val session = token(context) ?: return@withLock false
        val date = load(context).summary?.date ?: return@withLock false
        try {
            Api.pillMark(session, date, id, time, s)
            if (token(context) != session) return@withLock false
            refresh(context)
        } catch (e: UnauthorizedException) {
            clearIfSession(context, session)
            false
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "pill failed", e)
            _state.value = _state.value.copy(error = tr("Не получилось отметить — проверь связь и обнови данные", "Couldn't mark it — check your connection and refresh"))
            false
        }
    }

    /** Сменить язык: сразу в приложении и на виджетах, потом на сервере — так же заговорит и бот. */
    suspend fun setLang(context: Context, code: String) {
        Lang.set(context, code)
        updateFitterWidgets(context)
        Reminders.schedule(context)
        val token = token(context) ?: return
        try {
            Api.setLang(token, code)
        } catch (e: UnauthorizedException) {
            clearIfSession(context, token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "lang failed", e)
        }
    }

    suspend fun logout(context: Context) {
        val session = token(context) ?: return
        try {
            Api.logout(session)
        } catch (_: UnauthorizedException) {
            // Сессия уже отозвана.
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Toast.makeText(context, tr("Не удалось отключить устройство. Повтори при подключении к интернету.", "Couldn't revoke this device. Try again when online."), Toast.LENGTH_LONG).show()
            return
        }
        clearIfSession(context, session)
    }

    internal suspend fun withSession(context: Context, session: String, update: () -> Unit) = lock.withLock {
        if (token(context) == session) update()
    }

    private suspend fun clearIfSession(context: Context, session: String) = lock.withLock {
        if (token(context) == session) clear(context)
    }

    private suspend fun clear(context: Context) {
        lastSuccessfulRefresh = null
        SessionToken.clear(prefs(context))
        LiveSync.stop()
        WorkoutStore.reset()
        SyncWorker.cancel(context)
        load(context)
        updateFitterWidgets(context)
        Reminders.schedule(context)
        NotificationManagerCompat.from(context).cancelAll()
    }
}
