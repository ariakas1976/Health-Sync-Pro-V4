package com.ariakas.intervalssync.sync

import com.ariakas.intervalssync.model.HealthJob
import org.json.JSONObject

object WellnessMapper {

    private fun has(
        o: JSONObject,
        k: String
    ) =
        o.has(k) &&
        !o.isNull(k) &&
        o.optString(k).isNotBlank()

    private fun number(
        o: JSONObject,
        k: String
    ) =
        o.optDouble(k)

    fun map(
        w: JSONObject
    ): List<HealthJob> {

        val date =
            w.optString("id")

        if (date.isBlank())
            return emptyList()

        val dateTime =
            w.optString("date_time")
                .ifBlank {
                    "${date}T08:00:00Z"
                }

        val jobs =
            mutableListOf<HealthJob>()

        fun add(
            endpoint: String,
            payload: JSONObject
        ) {
            jobs.add(
                HealthJob(
                    date,
                    endpoint,
                    payload.toString()
                )
            )
        }

        if (has(w, "hrv")) {

            add(
                "metrics/hrv",
                JSONObject()
                    .put(
                        "date_time",
                        dateTime
                    )
                    .put(
                        "rmssd",
                        number(w, "hrv")
                    )
                    .put(
                        "measurement_type",
                        "unknown"
                    )
                    .put(
                        "source",
                        "api"
                    )
            )
        }

        if (has(w, "restingHR")) {

            add(
                "metrics/heartRateRest",
                JSONObject()
                    .put(
                        "date_time",
                        dateTime
                    )
                    .put(
                        "heart_rate",
                        number(
                            w,
                            "restingHR"
                        ).toInt()
                    )
                    .put(
                        "source",
                        "api"
                    )
            )
        }

        val sleep =
            JSONObject()
                .put(
                    "date_time",
                    dateTime
                )
                .put(
                    "is_nap",
                    false
                )
                .put(
                    "source",
                    "api"
                )

        fun minutes(
            source: String,
            target: String
        ) {
            if (has(w, source)) {

                sleep.put(
                    target,
                    (
                        number(
                            w,
                            source
                        ) / 60.0
                    ).toInt()
                )
            }
        }

        minutes(
            "sleepSecs",
            "duration"
        )

        minutes(
            "sleepRemSecs",
            "rem_duration"
        )

        if (!sleep.has("rem_duration")) {

            minutes(
                "remSleepSecs",
                "rem_duration"
            )
        }

        minutes(
            "sleepLightSecs",
            "light_sleep_duration"
        )

        if (!sleep.has("light_sleep_duration")) {

            minutes(
                "lightSleepSecs",
                "light_sleep_duration"
            )
        }

        minutes(
            "sleepDeepSecs",
            "deep_sleep_duration"
        )

        if (!sleep.has("deep_sleep_duration")) {

            minutes(
                "deepSleepSecs",
                "deep_sleep_duration"
            )
        }

        minutes(
            "sleepAwakeSecs",
            "awake_duration"
        )

        if (!sleep.has("awake_duration")) {

            minutes(
                "awakeSleepSecs",
                "awake_duration"
            )
        }

        if (has(w, "sleepScore")) {

            sleep.put(
                "quality_100",
                number(
                    w,
                    "sleepScore"
                ).toInt()
                    .coerceIn(
                        0,
                        100
                    )
            )
        }

        if (has(
                w,
                "avgSleepingHR"
            )
        ) {

            sleep.put(
                "hr_average",
                number(
                    w,
                    "avgSleepingHR"
                ).toInt()
            )
        }

        if (has(w, "spO2")) {

            sleep.put(
                "spo2_average",
                number(
                    w,
                    "spO2"
                )
            )

        } else if (
            has(
                w,
                "spo2"
            )
        ) {

            sleep.put(
                "spo2_average",
                number(
                    w,
                    "spo2"
                )
            )
        }

        if (sleep.length() > 3) {

            add(
                "metrics/sleep",
                sleep
            )
        }

        if (
            has(
                w,
                "systolic"
            ) &&
            has(
                w,
                "diastolic"
            )
        ) {

            add(
                "metrics/bloodPressure",
                JSONObject()
                    .put(
                        "date_time",
                        dateTime
                    )
                    .put(
                        "systolic",
                        number(
                            w,
                            "systolic"
                        ).toInt()
                    )
                    .put(
                        "diastolic",
                        number(
                            w,
                            "diastolic"
                        ).toInt()
                    )
                    .put(
                        "source",
                        "api"
                    )
            )
        }

        if (has(
                w,
                "bloodGlucose"
            )
        ) {

            add(
                "metrics/bloodGlucose",
                JSONObject()
                    .put(
                        "date_time",
                        dateTime
                    )
                    .put(
                        "blood_glucose",
                        number(
                            w,
                            "bloodGlucose"
                        )
                    )
                    .put(
                        "source",
                        "api"
                    )
            )
        }

        for (
            field in listOf(
                "bodyTemperature",
                "bodyTemp",
                "temperature"
            )
        ) {

            if (has(w, field)) {

                val t =
                    number(
                        w,
                        field
                    )

                if (t in 30.0..45.0) {

                    add(
                        "metrics/bodyTemperature",
                        JSONObject()
                            .put(
                                "date_time",
                                dateTime
                            )
                            .put(
                                "temperature",
                                t
                            )
                            .put(
                                "location",
                                "unknown"
                            )
                    )
                }

                break
            }
        }

        val mental =
            JSONObject()
                .put(
                    "date",
                    date
                )

        for (
            field in listOf(
                "fatigue",
                "stress",
                "mood"
            )
        ) {

            if (has(w, field)) {

                mental.put(
                    field,
                    number(
                        w,
                        field
                    )
                        .toInt()
                        .coerceIn(
                            0,
                            10
                        )
                )
            }
        }

        if (mental.length() > 1) {

            add(
                "metrics/mental",
                mental
            )
        }

        return jobs
    }
}
