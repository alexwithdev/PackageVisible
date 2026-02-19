package com.test.testpackagevisible

import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.BufferedReader
import java.io.InputStreamReader

object LogCatcher {
    private const val TAG = "LogCatcher"

    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: StateFlow<List<LogEntry>> = _logs.asStateFlow()

    private var logcatProcess: Process? = null
    private var isRunning = false
    private var captureJob: Job? = null

    /**
     * 开始捕获当前应用的日志
     */
    fun startCapturing(packageName: String) {
        if (isRunning) {
            Log.w(TAG, "日志捕获已在运行")
            return
        }

        isRunning = true
        captureJob = CoroutineScope(Dispatchers.IO).launch {
            try {
                // 清空之前的日志缓冲
                Runtime.getRuntime().exec("logcat -c").waitFor()

                // 启动 logcat 进程，只捕获当前应用的日志
                val command = arrayOf(
                    "logcat",
                    "-v", "time",
                    "--pid=${android.os.Process.myPid()}"
                )

                logcatProcess = Runtime.getRuntime().exec(command)
                val reader = BufferedReader(InputStreamReader(logcatProcess!!.inputStream))

                Log.i(TAG, "开始捕获日志，PID: ${android.os.Process.myPid()}, Package: $packageName")

                while (isRunning) {
                    val line = reader.readLine() ?: break
                    parseLine(line)
                }

            } catch (e: Exception) {
                Log.e(TAG, "捕获日志失败: ${e.message}", e)
            }
        }
    }

    /**
     * 停止捕获日志
     */
    fun stopCapturing() {
        isRunning = false
        captureJob?.cancel()
        logcatProcess?.destroy()
        logcatProcess = null
        Log.i(TAG, "停止捕获日志")
    }

    /**
     * 清空已捕获的日志
     */
    fun clearLogs() {
        _logs.value = emptyList()
    }

    /**
     * 导出日志为文本
     */
    fun exportLogsAsText(): String {
        return _logs.value.joinToString("\n") { entry ->
            val time = java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.getDefault())
                .format(java.util.Date(entry.timestamp))
            "[$time] [${entry.level.name}] ${entry.message}"
        }
    }

    /**
     * 解析 logcat 输出行
     * 格式示例: 02-17 15:30:45.123 I/TestTag( 1234): This is a log message
     */
    private fun parseLine(line: String) {
        try {
            // 匹配格式: 02-17 15:30:45.123 I/TestTag( 1234): message
            val regex = """^\d{2}-\d{2}\s+(\d{2}:\d{2}:\d{2}\.\d{3})\s+([VDIWEF])/(.+?)(?:\(\s*\d+\))?:\s*(.+)$""".toRegex()
            val match = regex.find(line)

            if (match != null) {
                val (time, levelChar, tag, message) = match.destructured

                val level = when (levelChar) {
                    "V", "D" -> LogLevel.DEBUG
                    "I" -> LogLevel.INFO
                    "W", "E", "F" -> LogLevel.ERROR
                    else -> LogLevel.INFO
                }

                val entry = LogEntry(
                    timestamp = System.currentTimeMillis(),
                    level = level,
                    message = "[$tag] $message"
                )

                _logs.value = _logs.value + entry

                // 限制日志数量，防止内存溢出（保留最新的 1000 条）
                if (_logs.value.size > 1000) {
                    _logs.value = _logs.value.takeLast(1000)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "解析日志行失败: $line", e)
        }
    }
}
