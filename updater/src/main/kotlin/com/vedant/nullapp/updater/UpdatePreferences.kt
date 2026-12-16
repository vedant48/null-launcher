package com.vedant.nullapp.updater

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Remembers when the updater last asked GitHub. Null is a launcher, so it
 * starts many times a day; without this every unlock would hit the network.
 */
class UpdatePreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("null_updater", Context.MODE_PRIVATE)

    fun lastCheckedAt(): Long = prefs.getLong(KEY_LAST_CHECK, 0L)

    fun markChecked(now: Long) {
        prefs.edit().putLong(KEY_LAST_CHECK, now).apply()
    }

    fun isDue(now: Long): Boolean = now - lastCheckedAt() >= CHECK_INTERVAL_MS

    companion object {
        private const val KEY_LAST_CHECK = "last_check"
        const val CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L
    }
}
