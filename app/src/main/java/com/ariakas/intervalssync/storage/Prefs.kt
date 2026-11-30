package com.ariakas.intervalssync.storage

import android.content.Context
import com.ariakas.intervalssync.model.Keys
import com.ariakas.intervalssync.model.SyncOptions

class Prefs(
    context: Context
) {

    private val prefs =
        context.getSharedPreferences(
            "settings",
            Context.MODE_PRIVATE
        )

    fun saveKeys(keys: Keys) {
        prefs.edit()
            .putString("intervals", keys.intervals)
            .putString("runalyze", keys.runalyze)
            .putString("clientId", keys.clientId)
            .putString("clientSecret", keys.clientSecret)
            .putString("refreshToken", keys.refreshToken)
            .putInt("days", keys.days)
            .apply()
    }

    fun loadKeys(): Keys {
        return Keys(
            intervals = prefs.getString(
                "intervals",
                ""
            ) ?: "",

            runalyze = prefs.getString(
                "runalyze",
                ""
            ) ?: "",

            clientId = prefs.getString(
                "clientId",
                ""
            ) ?: "",

            clientSecret = prefs.getString(
                "clientSecret",
                ""
            ) ?: "",

            refreshToken = prefs.getString(
                "refreshToken",
                ""
            ) ?: "",

            days = prefs.getInt(
                "days",
                14
            )
        )
    }

    fun saveOptions(
        options: SyncOptions
    ) {
        prefs.edit()
            .putBoolean(
                "sync_strava",
                options.strava
            )
            .putBoolean(
                "sync_runalyze_activities",
                options.runalyzeActivities
            )
            .putBoolean(
                "sync_runalyze_health",
                options.runalyzeHealth
            )
            .putBoolean(
                "sync_drive",
                options.drive
            )
            .putString(
                "drive_uri",
                options.driveUri
            )
            .apply()
    }

    fun loadOptions(): SyncOptions {
        return SyncOptions(
            strava = prefs.getBoolean(
                "sync_strava",
                true
            ),

            runalyzeActivities =
                prefs.getBoolean(
                    "sync_runalyze_activities",
                    true
                ),

            runalyzeHealth =
                prefs.getBoolean(
                    "sync_runalyze_health",
                    true
                ),

            drive = prefs.getBoolean(
                "sync_drive",
                false
            ),

            driveUri = prefs.getString(
                "drive_uri",
                ""
            ) ?: ""
        )
    }

    fun saveSummary(
        text: String
    ) {
        prefs.edit()
            .putString(
                "last_summary",
                text
            )
            .apply()
    }

    fun summary(): String {
        return prefs.getString(
            "last_summary",
            "Todavía no se ha realizado ninguna sincronización."
        ) ?: "Todavía no se ha realizado ninguna sincronización."
    }
}
