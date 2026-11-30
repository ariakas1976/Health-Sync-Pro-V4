package com.ariakas.intervalssync

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ariakas.intervalssync.databinding.ActivityLogsBinding
import com.ariakas.intervalssync.storage.LogStore

class LogsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLogsBinding
    private lateinit var logStore: LogStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLogsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        logStore = LogStore(this)

        refreshLogs()

        binding.clearLogs.setOnClickListener {
            logStore.clear()
            refreshLogs()
        }

        binding.back.setOnClickListener {
            finish()
        }
    }

    private fun refreshLogs() {
        binding.logText.text = logStore.read()
    }
}
