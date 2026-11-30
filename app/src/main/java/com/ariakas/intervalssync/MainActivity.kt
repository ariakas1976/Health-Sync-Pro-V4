package com.ariakas.intervalssync

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.ariakas.intervalssync.databinding.ActivityMainBinding
import com.ariakas.intervalssync.model.Keys
import com.ariakas.intervalssync.model.SyncOptions
import com.ariakas.intervalssync.network.IntervalsApi
import com.ariakas.intervalssync.network.RunalyzeApi
import com.ariakas.intervalssync.network.StravaApi
import com.ariakas.intervalssync.storage.LogStore
import com.ariakas.intervalssync.storage.Prefs
import com.ariakas.intervalssync.storage.SyncStore
import com.ariakas.intervalssync.sync.SyncManager
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: Prefs

    private val folderPicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocumentTree()
        ) { uri: Uri? ->

            if (uri == null) return@registerForActivityResult

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) {
            }

            binding.driveUri.text = uri.toString()
            saveSettings()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = Prefs(this)

        fillSettings()

        binding.save.setOnClickListener {
            saveSettings()
            show("✅ Configuración guardada")
        }

        binding.test.setOnClickListener {
            background {
                testConnections(readKeys())
            }
        }

        binding.logs.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    LogsActivity::class.java
                )
            )
        }

        binding.pickDrive.setOnClickListener {
            folderPicker.launch(null)
        }

        binding.sync.setOnClickListener {
            startSync()
        }
    }

    private fun readKeys(): Keys {
        return Keys(
            binding.intervals.text.toString().trim(),
            binding.runalyze.text.toString().trim(),
            binding.clientId.text.toString().trim(),
            binding.clientSecret.text.toString().trim(),
            binding.refreshToken.text.toString().trim(),
            (binding.days.text.toString()
                .toIntOrNull() ?: 14)
                .coerceIn(1, 3650)
        )
    }

    private fun readOptions(): SyncOptions {
        return SyncOptions(
            strava = binding.useStrava.isChecked,
            runalyzeActivities =
            binding.useRunalyzeActivities.isChecked,
            runalyzeHealth =
            binding.useRunalyzeHealth.isChecked,
            drive = binding.useDrive.isChecked,
            driveUri = binding.driveUri.text.toString()
        )
    }

    private fun saveSettings() {
        prefs.saveKeys(readKeys())
        prefs.saveOptions(readOptions())
    }

    private fun fillSettings() {

        val k = prefs.loadKeys()
        val o = prefs.loadOptions()

        binding.intervals.setText(k.intervals)
        binding.runalyze.setText(k.runalyze)
        binding.clientId.setText(k.clientId)
        binding.clientSecret.setText(k.clientSecret)
        binding.refreshToken.setText(k.refreshToken)
        binding.days.setText(k.days.toString())

        binding.useStrava.isChecked = o.strava
        binding.useRunalyzeActivities.isChecked =
            o.runalyzeActivities
        binding.useRunalyzeHealth.isChecked =
            o.runalyzeHealth
        binding.useDrive.isChecked = o.drive

        binding.driveUri.text = o.driveUri
        binding.summary.text = prefs.summary()
    }

    private fun testConnections(k: Keys) {

        try {
            IntervalsApi(k.intervals).test()
            show("✅ Intervals conectado", true)
        } catch (e: Exception) {
            show(
                "❌ Intervals falla: ${e.message}",
                true
            )
        }

        try {
            StravaApi(k).accessToken()
            show("✅ Strava conectado", true)
        } catch (e: Exception) {
            show(
                "❌ Strava falla: ${e.message}",
                true
            )
        }

        try {
            RunalyzeApi(k.runalyze).test()
            show(
                "✅ Runalyze conectado",
                true
            )
        } catch (e: Exception) {
            show(
                "❌ Runalyze falla: ${e.message}",
                true
            )
        }
    }

    private fun startSync() {

        val keys = readKeys()
        val options = readOptions()

        if (
            !options.strava &&
            !options.runalyzeActivities &&
            !options.runalyzeHealth &&
            !options.drive
        ) {

            show(
                "❌ Selecciona al menos un destino"
            )

            return
        }

        saveSettings()

        binding.activitiesProgress.progress = 0
        binding.healthProgress.progress = 0

        val logs = LogStore(this)

        background {

            logs.add("Inicio sincronización")

            val result =
                SyncManager(
                    this,
                    keys,
                    options,
                    SyncStore(this),
                    logs::add
                ) { type, done, total ->

                    runOnUiThread {

                        val percent =
                            if (total <= 0)
                                100
                            else
                                (done * 100 / total)

                        if (type == "activities") {

                            binding.activitiesProgress.progress =
                                percent

                            binding.activitiesPercent.text =
                                "$percent% ($done/$total)"

                        } else {

                            binding.healthProgress.progress =
                                percent

                            binding.healthPercent.text =
                                "$percent% ($done/$total)"
                        }
                    }
                }.run()

            val summary =
                """
                Actividades
                ✓ ${result.activities.sent} enviadas
                ⚠ ${result.activities.skipped} omitidas
                ✗ ${result.activities.errors} errores

                Salud
                ✓ ${result.health.sent} enviadas
                ⚠ ${result.health.skipped} omitidas
                ✗ ${result.health.errors} errores
                """.trimIndent()

            prefs.saveSummary(summary)

            runOnUiThread {
                binding.summary.text = summary
            }

            logs.add("Fin sincronización")
        }
    }

    private fun background(
        action: () -> Unit
    ) {

        binding.test.isEnabled = false
        binding.sync.isEnabled = false

        show("Trabajando…")

        thread {

            try {
                action()

            } catch (e: Exception) {

                show(
                    "❌ ${e.javaClass.simpleName}: ${e.message}",
                    true
                )

            } finally {

                runOnUiThread {

                    binding.test.isEnabled = true
                    binding.sync.isEnabled = true
                }
            }
        }
    }

    private fun show(
        text: String,
        append: Boolean = false
    ) = runOnUiThread {

        if (append)
            binding.status.append("$text\n")
        else
            binding.status.text = text
    }
}
