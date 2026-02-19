package com.test.testpackagevisible.domain.usecase

import com.test.testpackagevisible.AppInfo
import com.test.testpackagevisible.LogManager
import com.test.testpackagevisible.data.datasource.DataSourceType
import com.test.testpackagevisible.domain.model.AppError
import com.test.testpackagevisible.domain.model.Result
import com.test.testpackagevisible.domain.repository.AppRepository

class GetInstalledAppsUseCase(
  private val repository: AppRepository
) {
  suspend operator fun invoke(dataSourceType: DataSourceType = DataSourceType.APPLICATIONS): Result<List<AppInfo>, AppError> {
    LogManager.logDebug("UseCase: 开始获取已安装应用，数据源类型: $dataSourceType")

    return when (val result = repository.getInstalledApps(dataSourceType)) {
      is Result.Success -> {
        val sortedApps = result.data.sortedBy { it.appName.lowercase() }
        LogManager.logInfo("UseCase: 应用列表排序完成，共 ${sortedApps.size} 个应用")
        Result.Success(sortedApps)
      }

      is Result.Error -> {
        LogManager.logError("UseCase: 获取应用列表失败 - ${result.error}")
        result
      }
    }
  }
}

