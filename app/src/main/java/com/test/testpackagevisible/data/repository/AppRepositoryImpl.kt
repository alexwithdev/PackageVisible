package com.test.testpackagevisible.data.repository

import com.test.testpackagevisible.AppInfo
import com.test.testpackagevisible.LogManager
import com.test.testpackagevisible.data.datasource.InstalledApplicationsDataSource
import com.test.testpackagevisible.data.datasource.DataSourceType
import com.test.testpackagevisible.data.datasource.QueryIntentActivitiesDataSource
import com.test.testpackagevisible.domain.model.AppError
import com.test.testpackagevisible.domain.model.Result
import com.test.testpackagevisible.domain.repository.AppRepository

class AppRepositoryImpl(
  private val installedApplicationsDataSource: InstalledApplicationsDataSource,
  private val queryIntentActivitiesDataSource: QueryIntentActivitiesDataSource
) : AppRepository {
  override suspend fun getInstalledApps(dataSourceType: DataSourceType): Result<List<AppInfo>, AppError> {
    return try {
      LogManager.logDebug("Repository: 开始获取应用列表，使用数据源: $dataSourceType")
      val apps = when (dataSourceType) {
        DataSourceType.APPLICATIONS -> installedApplicationsDataSource.getInstalledApps()
        DataSourceType.QUERIES -> queryIntentActivitiesDataSource.getInstalledApps()
      }
      LogManager.logInfo("Repository: 成功获取应用列表，共 ${apps.size} 个应用")
      Result.Success(apps)
    } catch (e: SecurityException) {
      LogManager.logError("Repository: 权限错误 - ${e.message}")
      Result.Error(AppError.PermissionError)
    } catch (e: Exception) {
      LogManager.logError("Repository: 未知错误 - ${e.message}")
      Result.Error(AppError.UnknownError(e))
    }
  }
}

