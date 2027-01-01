/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 *
 *  File added on 2027-01-01 by the Graballamadas fork. It is not part of the original project.
 */

package com.kitsumed.shizucallrecorder.services.shell.utils

import com.kitsumed.shizucallrecorder.utils.AppLogger
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Guarantees that the elevated shell process ends even if the audio cleanup hangs.
 *
 * The system releases the AudioRecord and AudioPolicy of a process when that process dies. A process stuck in its
 * cleanup never dies, and can outlive the app (even its uninstallation), keeping whatever audio resources it still holds.
 */
object ExitWatchdog {
    /** Longer than the worst case of a normal stop (about 10 seconds), so a slow stop is never cut short. */
    const val TIMEOUT_MS = 15_000L

    class Handle internal constructor(private val finished: CountDownLatch) {
        /** Call when the cleanup finished and the process may keep running. */
        fun cancel() = finished.countDown()
    }

    /**
     * Ends the process if [Handle.cancel] is not called within [timeoutMs].
     * Uses halt() and not exit(), since exit() would wait for the very shutdown hook that may be stuck.
     */
    fun arm(
        timeoutMs: Long = TIMEOUT_MS,
        onTimeout: () -> Unit = { Runtime.getRuntime().halt(1) }
    ): Handle {
        val finished = CountDownLatch(1)
        Thread({
            if (!finished.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                // Log from another thread: logging uses IPC and must not delay the exit.
                Thread { runCatching { AppLogger.e("SCR:ExitWatchdog", "Audio cleanup stuck for $timeoutMs ms. Forcing the process to exit.") } }
                    .apply { isDaemon = true }.start()
                runCatching { Thread.sleep(200) }
                onTimeout()
            }
        }, "ExitWatchdog").apply { isDaemon = true }.start()
        return Handle(finished)
    }
}
