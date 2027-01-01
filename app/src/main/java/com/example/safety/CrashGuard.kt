package com.example.safety

import android.content.Context
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class CrashReport(
    val title: String,
    val message: String,
    val timestampMs: Long = System.currentTimeMillis(),
)

/**
 * Top-level runtime crash guard & safe-boot recovery helper.
 * Acts as the native Android equivalent of ErrorBoundary + window.onerror + unhandledrejection.
 *
 * Uses a tiny separate SharedPreferences file ("votebox_crash_guard") strictly for recording
 * crash reports so "Safe Reset (Clear votebox_state_v1 only)" never loses diagnostic context
 * and only clears the votebox_state_v1 store.
 */
object CrashGuard {
    private const val PREFS_NAME = "votebox_crash_guard"
    private const val KEY_LAST_MESSAGE = "last_crash_message"
    private const val KEY_LAST_TIME = "last_crash_time"
    private const val KEY_CRASH_COUNT = "consecutive_crash_count"

    private val _crashState = MutableStateFlow<CrashReport?>(null)
    val crashState: StateFlow<CrashReport?> = _crashState.asStateFlow()

    @Volatile
    private var installed = false
    private var previousHandler: Thread.UncaughtExceptionHandler? = null

    fun install(context: Context) {
        val appContext = context.applicationContext
        // Surface any crash persisted from a previous aborted launch
        val persisted = readPersistedCrash(appContext)
        if (persisted != null && _crashState.value == null) {
            _crashState.value = persisted
        }

        if (installed) return
        installed = true
        previousHandler = Thread.getDefaultUncaughtExceptionHandler()

        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val summary = formatError(throwable)
            persistCrash(appContext, summary)
            _crashState.value = CrashReport(
                title = "VoteBox Hit an Unexpected Error",
                message = summary,
            )

            val isMain = Looper.myLooper() == Looper.getMainLooper()
            if (!isMain) {
                // Background thread exception: keep process alive and show fallback screen on UI
                Handler(Looper.getMainLooper()).post {
                    _crashState.value = CrashReport(
                        title = "VoteBox Recovered Safely",
                        message = summary,
                    )
                }
            } else {
                // Main thread fatal error: delegate cleanly so Android can restart into fallback UI
                previousHandler?.uncaughtException(thread, throwable)
            }
        }
    }

    fun reportNonFatal(
        context: Context? = null,
        title: String = "VoteBox Recovered Safely",
        throwable: Throwable,
    ) {
        val summary = formatError(throwable)
        if (context != null) {
            persistCrash(context.applicationContext, summary)
        }
        _crashState.value = CrashReport(
            title = title,
            message = summary,
        )
    }

    fun clearCrash(context: Context) {
        _crashState.value = null
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_LAST_MESSAGE)
                .remove(KEY_LAST_TIME)
                .putInt(KEY_CRASH_COUNT, 0)
                .commit()
        }
    }

    /**
     * Deletes ONLY the "votebox_state_v1" DataStore file on disk as a last-resort recovery
     * without wiping unrelated preferences or crashing.
     */
    fun quarantineAndDeleteVoteBoxStateFile(context: Context): Boolean {
        return runCatching {
            val appCtx = context.applicationContext
            val datastoreDir = File(appCtx.filesDir, "datastore")
            val target = File(datastoreDir, "votebox_state_v1.preferences_pb")
            val backup = File(datastoreDir, "votebox_state_v1.corrupt.bak")
            if (target.exists()) {
                runCatching { target.copyTo(backup, overwrite = true) }
                target.delete()
            } else {
                true
            }
        }.getOrDefault(false)
    }

    private fun formatError(throwable: Throwable): String {
        val type = throwable::class.simpleName ?: "Exception"
        val detail = throwable.localizedMessage?.trim().orEmpty()
        return if (detail.isNotEmpty()) "$type: $detail" else type
    }

    private fun persistCrash(context: Context, message: String) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val prevCount = prefs.getInt(KEY_CRASH_COUNT, 0)
            prefs.edit()
                .putString(KEY_LAST_MESSAGE, message.take(360))
                .putLong(KEY_LAST_TIME, System.currentTimeMillis())
                .putInt(KEY_CRASH_COUNT, prevCount + 1)
                .commit()
        }
    }

    private fun readPersistedCrash(context: Context): CrashReport? {
        return runCatching {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val msg = prefs.getString(KEY_LAST_MESSAGE, null)?.takeIf { it.isNotBlank() }
                ?: return@runCatching null
            val time = prefs.getLong(KEY_LAST_TIME, System.currentTimeMillis())
            CrashReport(
                title = "Recovered From Previous Crash",
                message = msg,
                timestampMs = time,
            )
        }.getOrNull()
    }
}
