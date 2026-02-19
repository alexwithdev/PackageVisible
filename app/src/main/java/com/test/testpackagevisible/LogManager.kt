package com.test.testpackagevisible

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

object LogManager {
    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs.asStateFlow()

    private val dateFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    fun logInfo(message: String) {
        addLog(LogLevel.INFO, message)
    }

    fun logDebug(message: String) {
        addLog(LogLevel.DEBUG, message)
    }

    fun logError(message: String) {
        addLog(LogLevel.ERROR, message)
    }

    private fun addLog(level: LogLevel, message: String) {
        val entry = LogEntry(
            timestamp = System.currentTimeMillis(),
            level = level,
            message = message
        )
        _logs.value = _logs.value + entry
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    fun exportLogsAsText(): String {
        return _logs.value.joinToString("\n") { entry ->
            val time = dateFormat.format(Date(entry.timestamp))
            "[$time] [${entry.level.name}] ${entry.message}"
        }
    }
}

