package com.test.testpackagevisible.domain.model

sealed class AppError {
  object PermissionError : AppError()
  data class SystemError(val message: String) : AppError()
  data class UnknownError(val throwable: Throwable) : AppError()
}

