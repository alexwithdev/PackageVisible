package com.test.testpackagevisible

enum class LogLevel {
    INFO,
    DEBUG,
    ERROR
}

data class LogEntry(
    val timestamp: Long,
    val level: LogLevel,
    val message: String
)

