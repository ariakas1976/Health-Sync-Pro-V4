package com.ariakas.intervalssync.sync

import com.ariakas.intervalssync.model.HealthJob
import com.ariakas.intervalssync.model.HttpFailure
import com.ariakas.intervalssync.model.Keys
import com.ariakas.intervalssync.model.SyncOptions
import com.ariakas.intervalssync.model.Totals
import com.ariakas.intervalssync.network.IntervalsApi
import com.ariakas.intervalssync.network.RunalyzeApi
import com.ariakas.intervalssync.network.StravaApi
import com.ariakas.intervalssync.network.WellnessMapper
import com.ariakas.intervalssync.storage.SyncStore
import java.time.LocalDate

data class SyncResult(
    val activities: Totals,
    val health: Totals
)

class SyncManager(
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
            end.minusDays(
                keys.days.toLong() - 1
            )

        val intervals =
            IntervalsApi(keys.intervals)

        val runalyze =
            RunalyzeApi(keys.runalyze)

        val strava =
            StravaApi(keys)

        val activityTotals =
            Totals()

        val activities =
            intervals.activities(
                start,
                end
            )

        val accessToken =
            try {
                if (options.strava)
                    strava.accessToken()
                else
                    ""
            } catch (e: Exception) {
                log(
                    "❌ Error obteniendo token Strava: ${e.message}"
                )
                ""
            }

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
                                "FIT (${file.size} bytes)"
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

                log(
                    "ℹ Actividad ${activity.name} preparada para Drive"
                )

                // La exportación real se añadirá
                // cuando creemos DriveExporter.kt
            }
        }

        val jobs =
            mutableListOf<HealthJob>()

        val wellness =
            intervals.wellness(
                start,
                end
            )

        for (i in 0 until wellness.length()) {

            val item =
                wellness.optJSONObject(i)
                    ?: continue

            jobs.addAll(
                WellnessMapper.map(item)
            )
        }

        val healthTotals =
            Totals()

        if (options.runalyzeHealth) {

            jobs.forEachIndexed { index, job ->

                progress(
                    "health",
                    index + 1,
                    jobs.size
                )

                log(
                    "Salud ${index + 1}/${jobs.size}"
                )

                val key =
                    "health|${job.date}|${job.endpoint}"

                if (store.isDone(key)) {

                    healthTotals.skipped++
                    return@forEachIndexed
                }

                try {

                    val duplicate =
                        runalyze.postHealth(
                            job.endpoint,
                            job.payload
                        )

                    store.markDone(key)

                    if (duplicate)
                        healthTotals.skipped++
                    else
                        healthTotals.sent++

                } catch (e: Exception) {

                    healthTotals.errors++

                    log(
                        diagnostic(
                            job.date,
                            job.endpoint,
                            e,
                            job.payload
                        )
                    )
                }
            }
        }

        progress(
            "activities",
            activities.size,
            activities.size
        )

        progress(
            "health",
            jobs.size,
            jobs.size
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
                    "${error.response.take(500)} | " +
                    "Payload: ${
                        payload
                            ?: error.sentPayload.orEmpty()
                    }"

        } else {

            "❌ $date | $endpoint | " +
                    "${error.javaClass.simpleName}: " +
                    "${error.message} | " +
                    "Payload: ${payload.orEmpty()}"
        }
    }
}
