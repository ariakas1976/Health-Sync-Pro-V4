package com.ariakas.intervalssync.sync

import android.content.Context
import com.ariakas.intervalssync.model.HttpFailure
import com.ariakas.intervalssync.model.Keys
import com.ariakas.intervalssync.model.SyncOptions
import com.ariakas.intervalssync.model.Totals
import com.ariakas.intervalssync.network.IntervalsApi
import com.ariakas.intervalssync.network.RunalyzeApi
import com.ariakas.intervalssync.network.StravaApi
import com.ariakas.intervalssync.storage.DriveExporter
import com.ariakas.intervalssync.storage.SyncStore
import java.time.LocalDate

data class SyncResult(
    val activities: Totals,
    val health: Totals
)

class SyncManager(
    private val context: Context,
    private val keys: Keys,
    private val options: SyncOptions,
    private val store: SyncStore,
    private val log: (String) -> Unit,
    private val progress: (
        type: String,
        completed: Int,
        total: Int
    ) -> Unit
) {

    fun run(): SyncResult {

        val end = LocalDate.now()
        val start =
            end.minusDays(keys.days.toLong() - 1)

        val intervals =
            IntervalsApi(keys.intervals)

        val runalyze =
            RunalyzeApi(keys.runalyze)

        val strava =
            StravaApi(keys)

        val activityTotals = Totals()

        val activities =
            intervals.activities(
                start,
                end
            )

        val accessToken =
            if (options.strava)
                strava.accessToken()
            else
                ""

        activities.forEachIndexed { index, activity ->

            progress(
                "activities",
                index + 1,
                activities.size
            )

            log(
                "Actividad ${index + 1}/${activities.size}"
            )

            val file =
                try {
                    intervals.activityFile(
                        activity.id
                    )
                } catch (e: Exception) {

                    activityTotals.errors++

                    log(
                        diagnostic(
                            activity.id,
                            "Intervals",
                            e,
                            null
                        )
                    )

                    return@forEachIndexed
                }

            if (options.strava) {

                val key =
                    "activity|strava|${activity.id}"

                if (!store.isDone(key)) {

                    try {

                        strava.upload(
                            accessToken,
                            file,
                            activity.name
                        )

                        store.markDone(key)
                        activityTotals.sent++

                    } catch (e: Exception) {

                        activityTotals.errors++

                        log(
                            diagnostic(
                                activity.id,
                                "strava",
                                e,
                                null
                            )
                        )
                    }

                } else {

                    activityTotals.skipped++
                }
            }

            if (options.runalyzeActivities) {

                val key =
                    "activity|runalyze|${activity.id}"

                if (!store.isDone(key)) {

                    try {

                        runalyze.uploadActivity(
                            file,
                            activity.name
                        )

                        store.markDone(key)
                        activityTotals.sent++

                    } catch (e: Exception) {

                        activityTotals.errors++

                        log(
                            diagnostic(
                                activity.id,
                                "runalyze",
                                e,
                                null
                            )
                        )
                    }

                } else {

                    activityTotals.skipped++
                }
            }

            if (options.drive) {

                try {

                    DriveExporter(context)
                        .saveFit(
                            options.driveUri,
                            "${activity.id}.fit",
                            file
                        )

                    log(
                        "✅ Drive: ${activity.name}"
                    )

                } catch (e: Exception) {

                    activityTotals.errors++

                    log(
                        "❌ Drive: ${e.message}"
                    )
                }
            }
        }

        progress(
            "activities",
            activities.size,
            activities.size
        )

        val healthTotals = Totals()

        // Temporalmente desactivado hasta rehacer
        // el mapeo Wellness -> Runalyze

        progress(
            "health",
            0,
            0
        )

        return SyncResult(
            activities = activityTotals,
            health = healthTotals
        )
    }

    private fun diagnostic(
        date: String,
        endpoint: String,
        error: Exception,
        payload: String?
    ): String {

        return if (error is HttpFailure) {

            "❌ $date | $endpoint | HTTP ${error.code} | " +
                "${error.response.take(500)} | Payload: " +
                "${payload ?: error.sentPayload.orEmpty()}"

        } else {

            "❌ $date | $endpoint | " +
                "${error.javaClass.simpleName}: ${error.message} | " +
                "Payload: ${payload.orEmpty()}"
        }
    }
}
