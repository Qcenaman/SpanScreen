package com.qcenaman.spanscreen

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.TaskInfo
import android.content.Context
import android.os.Handler
import android.util.Log
import java.lang.reflect.Field

/**
 * Runs with shell rights. Some apps (Artemis, for one) see the wall as an external monitor and open a
 * control panel on the phone's own screen, on top of SpanScreen. This puts SpanScreen back in front.
 */
class TaskGuard(base: Context, private val gamePackage: String) {
    @SuppressLint("DiscouragedPrivateApi")
    private val am: ActivityManager = ActivityManager::class.java
        .getDeclaredConstructor(Context::class.java, Handler::class.java)
        .apply { isAccessible = true }.newInstance(ShellContext(base), null)

    /** Watches for [WATCH_MS]; [active] ends it early when the game stops. */
    @SuppressLint("MissingPermission") // runs as the shell user, which holds REORDER_TASKS; the app itself never calls this
    fun watch(taskId: Int, active: () -> Boolean) {
        val end = System.nanoTime() + WATCH_MS * 1_000_000
        while (active() && System.nanoTime() < end) {
            if (gameCoversScreen(taskId)) {
                Log.i(TAG, "$gamePackage opened a screen over SpanScreen; bringing task $taskId back")
                am.moveTaskToFront(taskId, 0)
            }
            Thread.sleep(STEP_MS)
        }
    }

    @Suppress("DEPRECATION")
    private fun gameCoversScreen(taskId: Int): Boolean = am.getRunningTasks(MAX_TASKS).any {
        it.id != taskId && it.topActivity?.packageName == gamePackage &&
            displayId.getInt(it) == 0 && visible.getBoolean(it)
    }

    private companion object {
        const val TAG = "SpanScreenGame"
        const val WATCH_MS = 4000L
        const val STEP_MS = 100L
        const val MAX_TASKS = 20
        val displayId: Field = TaskInfo::class.java.getField("displayId")
        val visible: Field = TaskInfo::class.java.getField("isVisible")
    }
}
